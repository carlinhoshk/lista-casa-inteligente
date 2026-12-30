package br.com.casalista.lista.suporte;

/** Resultado de um chamado aberto: o número e o link da issue para o Muse mostrar ao morador. */
public record ChamadoCriadoResponse(int numero, String url, String mensagem) {
}
