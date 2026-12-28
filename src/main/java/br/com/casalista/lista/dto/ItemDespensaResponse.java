package br.com.casalista.lista.dto;

import br.com.casalista.lista.model.ItemDespensa;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Item da despensa como sai na API, incluindo a ficha "Última Descrição do Produto". */
public record ItemDespensaResponse(
        Long id,
        String nome,
        BigDecimal quantidade,
        String unidade,
        String categoria,
        BigDecimal quantidadeMinima,
        LocalDate validade,
        String codigoExterno,
        BigDecimal ultimoPrecoUnitario,
        String ultimaDescricao,
        String statusProduto,
        LocalDateTime descricaoAtualizadaEm,
        String descricaoPor,
        String descricaoFonte,
        BigDecimal consumoDiarioEstimado,
        LocalDate dataUltimaCompra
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
                item.getUltimoPrecoUnitario(),
                item.getUltimaDescricao(),
                item.getStatusProduto() != null ? item.getStatusProduto().name() : null,
                item.getDescricaoAtualizadaEm(),
                item.getDescricaoPor() != null ? item.getDescricaoPor().getNome() : null,
                item.getDescricaoFonte() != null ? item.getDescricaoFonte().name() : null,
                item.getConsumoDiarioEstimado(),
                item.getDataUltimaCompra()
        );
    }
}
