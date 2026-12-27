package br.com.casalista.lista.model;

/**
 * Categoria (e corredor do supermercado) de um item.
 *
 * <p>A {@code ordemCorredor} define a sequência em que os itens são apresentados
 * na lista organizada (Sprint 2): primeiro hortifrúti, por último limpeza.
 * Agrupar por corredor evita voltar às compras por um item esquecido no início.</p>
 */
public enum CategoriaItem {

    HORTIFRUTI(1, "Hortifrúti"),
    ACOUGUE_E_PEIXARIA(2, "Açougue e peixaria"),
    LATICINIOS(3, "Laticínios e frios"),
    MERCEARIA(4, "Mercearia"),
    BEBIDAS(5, "Bebidas"),
    HIGIENE(6, "Higiene pessoal"),
    LIMPEZA(7, "Limpeza"),
    OUTROS(99, "Outros");

    /** Posição do corredor na ordem de compras. */
    private final int ordemCorredor;

    /** Rótulo amigável exibido na API/UI. */
    private final String rotulo;

    CategoriaItem(int ordemCorredor, String rotulo) {
        this.ordemCorredor = ordemCorredor;
        this.rotulo = rotulo;
    }

    public int getOrdemCorredor() {
        return ordemCorredor;
    }

    public String getRotulo() {
        return rotulo;
    }
}
