package br.com.casalista.lista.dto;

import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;

/** Corpo do POST /api/casas. O orçamento é opcional (null = sem controle de orçamento). */
public record CriarCasaRequest(

        @NotBlank(message = "informe o nome da casa")
        String nome,

        BigDecimal orcamentoMensal
) {
}
