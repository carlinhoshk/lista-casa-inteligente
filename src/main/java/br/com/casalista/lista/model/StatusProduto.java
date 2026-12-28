package br.com.casalista.lista.model;

/**
 * Estado percebido de um produto na despensa (Sprint 9).
 *
 * <p>É a parte estruturada da "Última Descrição do Produto": o texto livre conta
 * o contexto, este enum permite filtrar/ordenar ("o que está quase acabando?").
 * Quem atualiza é o Muse de cada morador, em nome dele, a partir da conversa.</p>
 */
public enum StatusProduto {
    CHEIO,
    METADE,
    QUASE_ACABANDO,
    ACABOU,
    VENCENDO
}
