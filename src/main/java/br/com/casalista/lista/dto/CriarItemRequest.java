package br.com.casalista.lista.dto;

import br.com.casalista.lista.model.CategoriaItem;
import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

/**
 * Corpo do POST de itens (lista e despensa compartilham a base).
 * {@code quantidadeMinima} só é usada na despensa; na lista é ignorado.
 */
public record CriarItemRequest(

        @NotBlank(message = "informe o nome do item")
        String nome,

        BigDecimal quantidade,
        String unidade,
        CategoriaItem categoria,
        BigDecimal precoEstimado,
        BigDecimal quantidadeMinima
) {
}
