package br.com.casalista.lista.exception;

import org.springframework.http.HttpStatus;

/** Erro de negócio da importação de nota (Foto 1): chave inválida, duplicidade, SEFAZ fora do ar etc. */
public class NotaFiscalException extends RuntimeException {

    private final HttpStatus status;

    public NotaFiscalException(HttpStatus status, String mensagem) {
        super(mensagem);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
