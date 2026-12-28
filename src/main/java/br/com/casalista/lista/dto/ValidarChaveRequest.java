package br.com.casalista.lista.dto;

import jakarta.validation.constraints.NotBlank;

/** Chave de acesso da NFC-e (44 dígitos do rodapé — Foto 1), com ou sem espaços. */
public record ValidarChaveRequest(
        @NotBlank(message = "informe a chave de 44 dígitos impressa no rodapé da nota")
        String chave
) {
}
