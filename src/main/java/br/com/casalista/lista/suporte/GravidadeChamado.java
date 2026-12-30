package br.com.casalista.lista.suporte;

/** Gravidade informada pelo morador (ou estimada pelo Muse); mapeia para os labels gravidade:*. */
public enum GravidadeChamado {
    BAIXA("Baixa", "gravidade:baixa"),
    MEDIA("Média", "gravidade:média"),
    ALTA("Alta", "gravidade:alta");

    private final String rotulo;
    private final String label;

    GravidadeChamado(String rotulo, String label) {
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
