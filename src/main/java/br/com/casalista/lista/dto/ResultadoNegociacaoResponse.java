package br.com.casalista.lista.dto;

import java.util.List;

/**
 * Resultado da negociação simulada entre os agentes dos moradores.
 *
 * <p>Se {@code aceito=true}, o item foi adicionado à lista ({@code itemAdicionado}
 * preenchido). Se há conflitos, nada é adicionado e cada conflito traz apenas o
 * rótulo PÚBLICO da restrição (ex.: "sem glúten") — exatamente como um agente
 * Muse deveria se comportar: sinalizar a incompatibilidade sem revelar o motivo.</p>
 */
public record ResultadoNegociacaoResponse(
        boolean aceito,
        String nomeItem,
        String mensagem,
        ItemListaResponse itemAdicionado,
        List<Conflito> conflitos
) {

    /** Conflito entre o item proposto e a restrição pública de outro morador. */
    public record Conflito(String morador, String restricaoPublica, String mensagem, String alternativaSugerida) {
    }
}
