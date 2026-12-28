package br.com.casalista.lista.model;

/**
 * De onde veio a última descrição de um produto.
 * Registra a proveniência para o Muse não tratar chute como fato:
 * fala do morador e foto valem mais que inferência da IA.
 */
public enum FonteDescricao {
    FALA_USUARIO,
    FOTO_GELADEIRA,
    FOTO_ARMARIO,
    NOTA_FISCAL,
    INFERENCIA_MUSE
}
