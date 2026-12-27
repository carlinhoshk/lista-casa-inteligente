package br.com.casalista.lista.model;

/**
 * Tipos de restrição alimentar/preferência de um morador.
 *
 * <p>O {@code rotuloPublico} é a ÚNICA representação que pode ser compartilhada
 * com o outro agente/morador (ex.: "sem glúten"). O motivo detalhado (ex.: doença
 * celíaca) fica guardado em {@code Restricao.motivoPrivado} e nunca sai nas DTOs
 * de negociação — privacidade por construção, como no Muse Network.</p>
 */
public enum TipoRestricao {

    GLUTEN("sem glúten"),
    LACTOSE("sem lactose"),
    VEGETARIANO("vegetariano"),
    VEGANO("vegano"),
    SEM_ACUCAR("sem açúcar adicionado"),
    OUTRA("restrição específica");

    private final String rotuloPublico;

    TipoRestricao(String rotuloPublico) {
        this.rotuloPublico = rotuloPublico;
    }

    public String getRotuloPublico() {
        return rotuloPublico;
    }
}
