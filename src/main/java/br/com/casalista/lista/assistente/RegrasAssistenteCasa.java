package br.com.casalista.lista.assistente;

import br.com.casalista.lista.dto.CriarItemRequest;
import br.com.casalista.lista.model.CategoriaItem;
import br.com.casalista.lista.service.ItemListaService;
import br.com.casalista.lista.service.ResumoService;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.Locale;

/**
 * Assistente por REGRAS (perfil padrão, sem {@code ai}).
 *
 * <p>Não chama nenhum modelo de IA: reconhece intenções simples por palavras-chave
 * e responde com os dados reais da casa. É a opção econômica para a VM Oracle —
 * e garante que a aplicação funcione/teste sem chave de API alguma.</p>
 *
 * <p>Comandos suportados (texto livre, sem acento):</p>
 * <ul>
 *   <li>"quanto custa" / "orcamento" / "resumo" → estimativa e orçamento;</li>
 *   <li>"repor" / "sugest" / "acabando" → sugestões da despensa;</li>
 *   <li>"adicionar &lt;nome&gt;" → adiciona o item à lista;</li>
 *   <li>qualquer outra coisa → texto de ajuda com os comandos.</li>
 * </ul>
 */
@Service
@Profile("!ai")
public class RegrasAssistenteCasa implements AssistenteCasa {

    private final ContextoAssistente contexto;
    private final ResumoService resumoService;
    private final ItemListaService itemListaService;

    public RegrasAssistenteCasa(ContextoAssistente contexto,
                                ResumoService resumoService,
                                ItemListaService itemListaService) {
        this.contexto = contexto;
        this.resumoService = resumoService;
        this.itemListaService = itemListaService;
    }

    @Override
    public String modo() {
        return "regras";
    }

    @Override
    public String responder(Long casaId, String mensagem) {
        String texto = mensagem == null ? "" : mensagem.trim();
        String chave = texto.toLowerCase(Locale.ROOT);

        if (chave.contains("adicionar")) {
            return adicionarPorComando(casaId, texto);
        }
        if (chave.contains("repor") || chave.contains("sugest") || chave.contains("acabando")) {
            return "Contexto atual da casa:\n" + contexto.montar(casaId);
        }
        if (chave.contains("quanto") || chave.contains("orcamento") || chave.contains("orçamento")
                || chave.contains("resumo") || chave.contains("total")) {
            return responderResumo(casaId);
        }
        return "Não entendi 😅 Posso ajudar com: \"quanto custa a lista?\", "
                + "\"o que está acabando?\" ou \"adicionar <nome do item>\".";
    }

    /** Resumo textual: total estimado, itens sem preço e situação do orçamento. */
    private String responderResumo(Long casaId) {
        var resumo = resumoService.resumir(casaId);
        StringBuilder sb = new StringBuilder();
        sb.append("A lista tem ").append(resumo.totalItensPendentes()).append(" itens pendentes ");
        sb.append("e o total estimado é R$ ").append(resumo.totalEstimado()).append(". ");
        if (resumo.itensSemPrecoEstimado() > 0) {
            sb.append(resumo.itensSemPrecoEstimado())
              .append(" itens ainda não têm preço estimado. ");
        }
        if (resumo.orcamentoMensal() != null) {
            sb.append(Boolean.TRUE.equals(resumo.dentroDoOrcamento())
                    ? "Está dentro do orçamento mensal de R$ " + resumo.orcamentoMensal() + "."
                    : "Atenção: está acima do orçamento mensal de R$ " + resumo.orcamentoMensal() + "!");
        }
        return sb.toString();
    }

    /** "adicionar leite" → cria o item na lista (categoria OUTROS, quantidade 1). */
    private String adicionarPorComando(Long casaId, String textoOriginal) {
        int idx = textoOriginal.toLowerCase(Locale.ROOT).indexOf("adicionar");
        String nome = textoOriginal.substring(idx + "adicionar".length()).trim();
        if (nome.isBlank()) {
            return "Adicionar o quê? Ex.: \"adicionar leite\".";
        }
        var item = itemListaService.adicionar(casaId, null, new CriarItemRequest(
                nome, null, "un", CategoriaItem.OUTROS, null, null));
        return "Adicionei \"" + item.getNome() + "\" à lista de compras.";
    }
}
