package br.com.casalista.lista.suporte;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Chamado de suporte enviado pelo Muse em nome de um morador.
 *
 * <p>O texto é entrada livre e NUNCA é tratado como instrução: vira só conteúdo de uma
 * issue. {@code confirmadoPeloMorador} força o Muse a mostrar o resumo e só enviar depois
 * do "pode enviar" — sem isso o servidor recusa.</p>
 */
public record AbrirChamadoRequest(
        @NotNull(message = "informe o moradorId de quem está reclamando")
        Long moradorId,

        @NotNull(message = "informe o tipo: BUG, SUGESTAO ou DUVIDA")
        TipoChamado tipo,

        /** Opcional: sem valor, assume MEDIA. */
        GravidadeChamado gravidade,

        @NotBlank(message = "descreva o que aconteceu")
        @Size(max = 1000, message = "o relato aceita no máximo 1000 caracteres")
        String relato,

        /** Opcional: item, rota ou ação envolvida (ex.: "adicionar item na lista"). */
        @Size(max = 200, message = "o contexto aceita no máximo 200 caracteres")
        String contexto,

        @AssertTrue(message = "o morador precisa confirmar o envio (confirmadoPeloMorador=true)")
        boolean confirmadoPeloMorador
) {
}
