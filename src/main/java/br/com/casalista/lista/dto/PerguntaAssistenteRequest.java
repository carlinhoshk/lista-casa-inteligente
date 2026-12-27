package br.com.casalista.lista.dto;

import jakarta.validation.constraints.NotBlank;

/** Corpo do POST .../assistente/perguntar: {"mensagem": "quanto custa a lista?"}. */
public record PerguntaAssistenteRequest(
        @NotBlank(message = "informe a pergunta/comando")
        String mensagem
) {
}
