package br.com.casalista.lista.dto;

import java.math.BigDecimal;

/**
 * Sugestão de reposição gerada a partir da despensa: item com estoque abaixo
 * do mínimo que ainda NÃO está na lista pendente. {@code quantidadeSugerida}
 * é o mínimo desejado (para repor até o nível mínimo).
 */
public record SugestaoReposicaoResponse(
        Long itemDespensaId,
        String nome,
        String categoria,
        BigDecimal quantidadeAtual,
        BigDecimal quantidadeMinima,
        BigDecimal quantidadeSugerida,
        String unidade
) {
}
