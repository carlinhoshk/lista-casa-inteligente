package br.com.casalista.lista.dto;

import java.util.List;

/**
 * Itens pendentes agrupados por categoria/corredor, já na ordem de compras
 * (hortifrúti primeiro, limpeza por último) — ver CategoriaItem.ordemCorredor.
 */
public record GrupoCorredorResponse(
        String categoria,
        String rotulo,
        int ordemCorredor,
        List<ItemListaResponse> itens
) {
}
