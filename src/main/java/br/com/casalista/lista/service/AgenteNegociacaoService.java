package br.com.casalista.lista.service;

import br.com.casalista.lista.dto.CriarItemRequest;
import br.com.casalista.lista.dto.ProporItemRequest;
import br.com.casalista.lista.dto.ResultadoNegociacaoResponse;
import br.com.casalista.lista.dto.ItemListaResponse;
import br.com.casalista.lista.exception.RecursoNaoEncontradoException;
import br.com.casalista.lista.model.Morador;
import br.com.casalista.lista.model.TipoRestricao;
import br.com.casalista.lista.repository.MoradorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Negociação simulada entre "agentes" dos moradores (Sprint 2).
 *
 * <p>No Muse Network real, o Muse de um morador propõe itens ao Muse do outro,
 * que confere as regras da sua pessoa antes de aceitar. Aqui simulamos isso com
 * palavras-chave: o agente de quem propõe consulta as restrições dos OUTROS
 * moradores; se o item for incompatível, ele NÃO entra na lista e a resposta
 * traz apenas o rótulo público da restrição + uma alternativa sugerida.</p>
 *
 * <p>Ponto didático central: o motivo privado da restrição nunca é consultado
 * nem sai daqui — só o {@link TipoRestricao#getRotuloPublico()}.</p>
 */
@Service
public class AgenteNegociacaoService {

    /**
     * Palavras-chave (minúsculas, sem acento tratado de forma simples) que
     * indicam incompatibilidade para cada tipo de restrição.
     * É uma heurística de estudo — um LLM faria o papel de forma mais flexível (Sprint 3).
     */
    private static final Map<TipoRestricao, List<String>> PALAVRAS_CHAVE = Map.of(
            TipoRestricao.GLUTEN, List.of("pão", "pao", "bolo", "massa", "trigo", "pizza", "macarrão", "macarrao", "cerveja", "farinha"),
            TipoRestricao.LACTOSE, List.of("leite", "queijo", "iogurte", "manteiga", "requeijão", "nata", "creme de leite"),
            TipoRestricao.VEGETARIANO, List.of("carne", "frango", "peixe", "presunto", "bacon", "linguiça", "salsicha", "atum"),
            TipoRestricao.VEGANO, List.of("carne", "frango", "peixe", "presunto", "bacon", "linguiça", "salsicha", "atum",
                    "leite", "queijo", "ovo", "mel", "iogurte", "manteiga"),
            TipoRestricao.SEM_ACUCAR, List.of("açúcar", "acucar", "refrigerante", "chocolate", "sorvete", "biscoito", "guaraná"),
            TipoRestricao.OUTRA, List.of()
    );

    private final MoradorRepository moradorRepository;
    private final MoradorService moradorService;
    private final ItemListaService itemListaService;

    public AgenteNegociacaoService(MoradorRepository moradorRepository,
                                   MoradorService moradorService,
                                   ItemListaService itemListaService) {
        this.moradorRepository = moradorRepository;
        this.moradorService = moradorService;
        this.itemListaService = itemListaService;
    }

    /**
     * Um agente propõe um item em nome de {@code request.moradorId()}.
     * A proposta é aceita somente se nenhum OUTRO morador tiver restrição
     * incompatível; nesse caso o item é adicionado à lista comum.
     */
    @Transactional
    public ResultadoNegociacaoResponse proporItem(Long casaId, ProporItemRequest request) {
        Morador proponente = moradorRepository.findById(request.moradorId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Morador não encontrado: " + request.moradorId()));

        String nomeItem = request.nome().trim();
        String nomeBusca = nomeItem.toLowerCase(Locale.ROOT);

        // Avalia apenas os outros moradores: é o agente DELES quem barra o item.
        List<ResultadoNegociacaoResponse.Conflito> conflitos = new ArrayList<>();
        for (Morador outro : moradorService.listarPorCasa(casaId)) {
            if (outro.getId().equals(proponente.getId())) {
                continue; // quem propôs já conhece as próprias restrições
            }
            outro.getRestricoes().forEach(restricao -> {
                if (ehIncompativel(nomeBusca, restricao.getTipo())) {
                    conflitos.add(new ResultadoNegociacaoResponse.Conflito(
                            outro.getNome(),
                            restricao.getTipo().getRotuloPublico(), // só o rótulo público!
                            "O item \"" + nomeItem + "\" pode não ser adequado para " + outro.getNome()
                                    + " (" + restricao.getTipo().getRotuloPublico() + ").",
                            alternativaSugerida(nomeItem, restricao.getTipo())));
                }
            });
        }

        if (!conflitos.isEmpty()) {
            return new ResultadoNegociacaoResponse(false, nomeItem,
                    "Item não adicionado: há conflito com a restrição de outro morador.",
                    null, conflitos);
        }

        // Sem conflitos: o item entra na lista comum, assinado pelo proponente.
        var item = itemListaService.adicionar(casaId, proponente.getId(), new CriarItemRequest(
                nomeItem, request.quantidade(), request.unidade(),
                request.categoria(), request.precoEstimado(), null));

        return new ResultadoNegociacaoResponse(true, nomeItem,
                "Item aceito por todos os agentes e adicionado à lista.",
                ItemListaResponse.de(item), List.of());
    }

    /** Heurística: o nome do item contém alguma palavra-chave da restrição? */
    private boolean ehIncompativel(String nomeItemMinusculo, TipoRestricao tipo) {
        return PALAVRAS_CHAVE.getOrDefault(tipo, List.of()).stream()
                .anyMatch(nomeItemMinusculo::contains);
    }

    /** Sugere uma versão compatível do mesmo item (sem revelar motivo algum). */
    private String alternativaSugerida(String nomeItem, TipoRestricao tipo) {
        return switch (tipo) {
            case GLUTEN -> nomeItem + " (versão sem glúten)";
            case LACTOSE -> nomeItem + " (versão sem lactose)";
            case VEGETARIANO, VEGANO -> "alternativa vegetal a " + nomeItem;
            case SEM_ACUCAR -> nomeItem + " (versão sem açúcar)";
            case OUTRA -> "confirmar com " + "o morador antes de adicionar";
        };
    }
}
