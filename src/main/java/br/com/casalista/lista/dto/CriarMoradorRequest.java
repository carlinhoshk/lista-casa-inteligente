package br.com.casalista.lista.dto;

import br.com.casalista.lista.model.TipoRestricao;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

/**
 * Corpo do POST /api/casas/{id}/moradores.
 * Cada restrição traz o tipo (público) e um motivo detalhado opcional (privado).
 */
public record CriarMoradorRequest(

        @NotBlank(message = "informe o nome do morador")
        String nome,

        List<RestricaoRequest> restricoes
) {

    /** Restrição declarada pelo morador; o motivo fica só no banco (ver Restricao). */
    public record RestricaoRequest(TipoRestricao tipo, String motivoPrivado) {
    }
}
