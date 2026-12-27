package br.com.casalista.lista.exception;

/** Lançada quando casa/morador/item não existe; convertida em HTTP 404 pelo TratamentoErros. */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
