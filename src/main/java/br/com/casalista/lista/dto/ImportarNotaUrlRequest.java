package br.com.casalista.lista.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Link completo da consulta resumida oficial (o QR do rodapé decodificado,
 * ex.: https://www.nfce.fazenda.sp.gov.br/NFCeConsultaPublica/Paginas/ConsultaQRCode.aspx?p=...).
 * É esse link — não OCR da foto — que o backend busca e interpreta.
 */
public record ImportarNotaUrlRequest(
        @NotBlank(message = "informe a URL completa da consulta resumida (link do QR do rodapé)")
        String urlConsulta
) {
}
