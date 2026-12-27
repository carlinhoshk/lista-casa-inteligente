package br.com.casalista.lista.dto;

/** Resposta do assistente, com o modo usado ("regras" no perfil padrão, "ia" no perfil ai). */
public record RespostaAssistenteResponse(String resposta, String modoAssistente) {
}
