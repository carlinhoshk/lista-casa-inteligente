package br.com.casalista.lista.dto;

import br.com.casalista.lista.model.FonteDescricao;
import br.com.casalista.lista.model.StatusProduto;
import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Atualização da ficha do produto ("Última Descrição") feita por um Muse em nome
 * de um morador. Todos os campos além de {@code texto} são opcionais: o Muse pode
 * registrar só o que o morador disse, sem inventar o resto.
 */
public record AtualizarDescricaoProdutoRequest(

        /** Morador em nome de quem o Muse está registrando (null = registro sem autor). */
        Long moradorId,

        @NotBlank(message = "informe o texto da descrição (ex.: 'metade do pacote, no armário alto')")
        String texto,

        StatusProduto status,
        FonteDescricao fonte,
        BigDecimal quantidadeAtual,
        BigDecimal consumoDiarioEstimado,
        LocalDate validade
) {
}
