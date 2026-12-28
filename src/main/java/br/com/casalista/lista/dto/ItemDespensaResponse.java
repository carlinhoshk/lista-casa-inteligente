package br.com.casalista.lista.dto;

import br.com.casalista.lista.model.ItemDespensa;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Item da despensa como sai na API. */
public record ItemDespensaResponse(
        Long id,
        String nome,
        BigDecimal quantidade,
        String unidade,
        String categoria,
        BigDecimal quantidadeMinima,
        LocalDate validade,
        String codigoExterno,
        BigDecimal ultimoPrecoUnitario
) {
    public static ItemDespensaResponse de(ItemDespensa item) {
        return new ItemDespensaResponse(
                item.getId(),
                item.getNome(),
                item.getQuantidade(),
                item.getUnidade(),
                item.getCategoria().name(),
                item.getQuantidadeMinima(),
                item.getValidade(),
                item.getCodigoExterno(),
                item.getUltimoPrecoUnitario()
        );
    }
}
