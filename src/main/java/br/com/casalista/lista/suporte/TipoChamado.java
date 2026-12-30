package br.com.casalista.lista.suporte;

/** Natureza do chamado; cada tipo vira um label do repositório e uma linha legível no corpo da issue. */
public enum TipoChamado {
    BUG("Bug", "bug"),
    SUGESTAO("Sugestão", "sugestão"),
    DUVIDA("Dúvida", "dúvida");

    private final String rotulo;
    private final String label;

    TipoChamado(String rotulo, String label) {
        this.rotulo = rotulo;
        this.label = label;
    }

    public String rotulo() {
        return rotulo;
    }

    public String label() {
        return label;
    }
}
