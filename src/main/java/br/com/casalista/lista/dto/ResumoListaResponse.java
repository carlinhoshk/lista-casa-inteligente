package br.com.casalista.lista.dto;

import java.math.BigDecimal;

/**
 * Resumo financeiro da lista pendente da casa.
 * {@code dentroDoOrcamento} é null quando a casa não tem orçamento mensal definido.
 */
public record ResumoListaResponse(
        int totalItensPendentes,
        int itensSemPrecoEstimado,
        BigDecimal totalEstimado,
        BigDecimal orcamentoMensal,
        Boolean dentroDoOrcamento
) {
}
