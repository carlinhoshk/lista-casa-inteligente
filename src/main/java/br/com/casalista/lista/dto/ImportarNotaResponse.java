package br.com.casalista.lista.dto;

import java.math.BigDecimal;

/** Resumo da importação de uma NFC-e pelo rodapé (Foto 1). */
public record ImportarNotaResponse(
        String chave,
        String emitente,
        int totalItensNaNota,
        int itensCriadosNaDespensa,
        int itensAtualizadosNaDespensa,
        BigDecimal valorTotal,
        BigDecimal desconto,
        BigDecimal valorPago
) {
}
