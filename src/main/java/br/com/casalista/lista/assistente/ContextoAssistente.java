package br.com.casalista.lista.assistente;

import br.com.casalista.lista.service.DespensaService;
import br.com.casalista.lista.service.ItemListaService;
import br.com.casalista.lista.service.ResumoService;
import org.springframework.stereotype.Component;

/**
 * Monta o contexto textual da casa que alimenta qualquer implementação do assistente.
 *
 * <p>É o equivalente, no nosso estudo, ao que o Muse conheceria do seu dono:
 * itens pendentes, estimativa/orçamento e o que está acabando na despensa.
 * Note que restrições aparecem aqui apenas pelos rótulos públicos — o motivo
 * privado jamais entra no contexto enviado a um modelo.</p>
 */
@Component
public class ContextoAssistente {

    private final ResumoService resumoService;
    private final ItemListaService itemListaService;
    private final DespensaService despensaService;

    public ContextoAssistente(ResumoService resumoService,
                              ItemListaService itemListaService,
                              DespensaService despensaService) {
        this.resumoService = resumoService;
        this.itemListaService = itemListaService;
        this.despensaService = despensaService;
    }

    /** Texto corrido (pt-BR) resumindo a casa para o assistente interpretar. */
    public String montar(Long casaId) {
        var resumo = resumoService.resumir(casaId);
        var pendentes = itemListaService.listarPendentes(casaId);
        var sugestoes = despensaService.sugerirReposicao(casaId);

        StringBuilder sb = new StringBuilder();
        sb.append("Itens pendentes na lista: ");
        if (pendentes.isEmpty()) {
            sb.append("(nenhum) ");
        } else {
            pendentes.forEach(i -> sb.append(i.getNome())
                    .append(" (").append(i.getQuantidade()).append(" ").append(i.getUnidade()).append(") " ));
        }
        sb.append("\nTotal estimado: R$ ").append(resumo.totalEstimado());
        sb.append(" | Itens sem preço estimado: ").append(resumo.itensSemPrecoEstimado());
        if (resumo.orcamentoMensal() != null) {
            sb.append(" | Orçamento mensal: R$ ").append(resumo.orcamentoMensal())
              .append(" | Dentro do orçamento: ").append(Boolean.TRUE.equals(resumo.dentroDoOrcamento()));
        }
        sb.append("\nSugestões de reposição (despensa abaixo do mínimo): ");
        if (sugestoes.isEmpty()) {
            sb.append("(nenhuma) ");
        } else {
            sugestoes.forEach(s -> sb.append(s.nome()).append(" "));
        }
        return sb.toString().trim();
    }
}
