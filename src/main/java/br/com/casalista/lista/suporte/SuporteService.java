package br.com.casalista.lista.suporte;

import br.com.casalista.lista.exception.RecursoNaoEncontradoException;
import br.com.casalista.lista.model.Morador;
import br.com.casalista.lista.service.MoradorService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Suporte (Sprint 14): transforma uma reclamação feita ao Muse numa issue do GitHub.
 *
 * <p>Fonte única para REST e MCP. Como a issue nasce de texto digitado por um morador
 * (e redigido por um agente), tudo aqui é tratado como dado não confiável:</p>
 * <ul>
 *   <li>o morador precisa existir na casa e ter confirmado o envio;</li>
 *   <li>menções {@code @usuario} são neutralizadas, para o chamado não notificar ninguém;</li>
 *   <li>o relato vai dentro de uma citação — nunca vira título, label ou instrução;</li>
 *   <li>há limite de chamados por casa por hora, para uma conversa em loop não esgotar
 *       a cota nem lotar o board;</li>
 *   <li>sem token configurado o suporte fica desligado (503), igual ao resto do sistema.</li>
 * </ul>
 *
 * <p>Para a equipe distinguir de uma issue aberta à mão, todo chamado do Muse leva o
 * label {@code origem:muse}, o prefixo {@code [Muse]} no título e um aviso no topo do corpo.</p>
 */
@Service
public class SuporteService {

    static final String LABEL_SUPORTE = "suporte";
    static final String LABEL_ORIGEM_MUSE = "origem:muse";
    private static final Duration JANELA = Duration.ofHours(1);

    private final GitHubIssues gitHub;
    private final MoradorService moradorService;
    private final String token;
    private final int limitePorHora;
    private final Map<Long, Deque<Instant>> envios = new HashMap<>();

    public SuporteService(GitHubIssues gitHub,
                          MoradorService moradorService,
                          @Value("${app.suporte.github-token:}") String token,
                          @Value("${app.suporte.limite-por-hora:5}") int limitePorHora) {
        this.gitHub = gitHub;
        this.moradorService = moradorService;
        this.token = token;
        this.limitePorHora = limitePorHora;
    }

    public ChamadoCriadoResponse abrir(Long casaId, AbrirChamadoRequest pedido) {
        if (token == null || token.isBlank()) {
            throw new SuporteException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Suporte nao configurado neste servidor (falta SUPORTE_GITHUB_TOKEN).");
        }
        Morador morador = moradorService.listarPorCasa(casaId).stream()
                .filter(m -> m.getId().equals(pedido.moradorId()))
                .findFirst()
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Morador " + pedido.moradorId() + " nao pertence a casa " + casaId));

        reservarVaga(casaId);

        GravidadeChamado gravidade = pedido.gravidade() == null ? GravidadeChamado.MEDIA : pedido.gravidade();
        List<String> labels = new ArrayList<>(List.of(LABEL_SUPORTE, LABEL_ORIGEM_MUSE,
                pedido.tipo().label(), gravidade.label()));

        var issue = gitHub.criar(montarTitulo(pedido.relato()),
                montarCorpo(casaId, morador, pedido, gravidade), labels);
        return new ChamadoCriadoResponse(issue.numero(), issue.url(),
                "Chamado #" + issue.numero() + " registrado. Obrigado por avisar!");
    }

    /** Janela deslizante em memória: simples e suficiente para um único container. */
    private synchronized void reservarVaga(Long casaId) {
        Instant agora = Instant.now();
        Deque<Instant> recentes = envios.computeIfAbsent(casaId, id -> new ArrayDeque<>());
        while (!recentes.isEmpty() && recentes.peekFirst().isBefore(agora.minus(JANELA))) {
            recentes.pollFirst();
        }
        if (recentes.size() >= limitePorHora) {
            throw new SuporteException(HttpStatus.TOO_MANY_REQUESTS,
                    "Muitos chamados nesta hora. Tente de novo mais tarde.");
        }
        recentes.addLast(agora);
    }

    private String montarTitulo(String relato) {
        String linha = limpar(relato).replaceAll("\\s+", " ").trim();
        if (linha.length() > 70) {
            linha = linha.substring(0, 67).trim() + "...";
        }
        return "[Muse] " + linha;
    }

    private String montarCorpo(Long casaId, Morador morador, AbrirChamadoRequest p, GravidadeChamado gravidade) {
        StringBuilder sb = new StringBuilder();
        sb.append("> 🤖 **Chamado criado pelo Muse** — enviado pelo assistente do morador, ")
                .append("com confirmação dele. Não foi aberto à mão.\n\n");
        sb.append("**Tipo:** ").append(p.tipo().rotulo()).append('\n');
        sb.append("**Gravidade:** ").append(gravidade.rotulo()).append('\n');
        sb.append("**Morador:** ").append(limpar(morador.getNome())).append(" (id ").append(morador.getId()).append(")\n");
        sb.append("**Casa:** ").append(casaId).append("\n\n");
        sb.append("**O que aconteceu**\n");
        for (String linha : limpar(p.relato()).split("\\R")) {
            sb.append("> ").append(linha).append('\n');
        }
        if (p.contexto() != null && !p.contexto().isBlank()) {
            sb.append("\n**Contexto:** `")
                    .append(limpar(p.contexto()).replace("`", "'").replaceAll("\\s+", " ").trim())
                    .append("`\n");
        }
        sb.append("\n_Origem: `POST /api/casas/").append(casaId).append("/suporte` · label `origem:muse`_\n");
        return sb.toString();
    }

    /** Neutraliza menções (@usuario) e remove caracteres de controle do texto livre. */
    static String limpar(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replaceAll("[\\p{Cntrl}&&[^\\r\\n\\t]]", "")
                .replaceAll("@(?=\\w)", "@\u200B");
    }
}
