package br.com.casalista.lista.suporte;

import org.springframework.http.HttpStatus;

/** Erro de negócio do suporte: não configurado (503), limite atingido (429) ou GitHub indisponível (502). */
public class SuporteException extends RuntimeException {

    private final HttpStatus status;

    public SuporteException(HttpStatus status, String mensagem) {
        super(mensagem);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
