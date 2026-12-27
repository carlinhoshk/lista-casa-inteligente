package br.com.casalista.lista.dto;

/** Corpo do PATCH de "marcar comprado": {"comprado": true|false}. */
public record MarcarCompradoRequest(boolean comprado) {
}
