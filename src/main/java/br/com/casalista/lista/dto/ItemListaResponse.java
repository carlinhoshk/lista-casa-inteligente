package br.com.casalista.lista.dto;

import br.com.casalista.lista.model.ItemLista;

import java.math.BigDecimal;

/** Item da lista como sai na API (adicionadoPor vira apenas o NOME de quem pediu). */
public record ItemListaResponse(
        Long id,
        String nome,
        BigDecimal quantidade,
        String unidade,
        String categoria,
        BigDecimal precoEstimado,
        boolean comprado,
        String adicionadoPor
) {
    public static ItemListaResponse de(ItemLista item) {
        return new ItemListaResponse(
                item.getId(),
                item.getNome(),
                item.getQuantidade(),
                item.getUnidade(),
                item.getCategoria().name(),
                item.getPrecoEstimado(),
                item.isComprado(),
                item.getAdicionadoPor() != null ? item.getAdicionadoPor().getNome() : null
        );
    }
}
