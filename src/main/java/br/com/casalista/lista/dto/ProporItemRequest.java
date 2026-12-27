package br.com.casalista.lista.dto;

import br.com.casalista.lista.model.CategoriaItem;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Pedido de um morador (via seu "agente") para incluir um item na lista comum.
 * A negociação (Sprint 2) avalia esse pedido contra as restrições dos OUTROS
 * moradores antes de ele entrar na lista.
 */
public record ProporItemRequest(

        @NotNull(message = "informe o moradorId de quem propõe o item")
        Long moradorId,

        @NotBlank(message = "informe o nome do item")
        String nome,

        BigDecimal quantidade,
        String unidade,
        CategoriaItem categoria,
        BigDecimal precoEstimado
) {
}
