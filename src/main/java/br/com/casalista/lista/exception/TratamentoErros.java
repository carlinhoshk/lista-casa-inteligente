package br.com.casalista.lista.exception;

import br.com.casalista.lista.suporte.SuporteException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

/**
 * Traduz exceções em respostas HTTP com corpo JSON simples e em português,
 * no lugar do erro padrão do Spring (verboso e em inglês).
 */
@RestControllerAdvice
public class TratamentoErros {

    /** Nota fiscal (Foto 1): status carrega a semântica (422 inválida, 409 duplicada, 502 SEFAZ). */
    @ExceptionHandler(NotaFiscalException.class)
    public ResponseEntity<Map<String, String>> tratarNotaFiscal(NotaFiscalException ex) {
        return ResponseEntity.status(ex.getStatus()).body(Map.of("erro", ex.getMessage()));
    }

    /** Suporte: 503 sem token, 429 no limite por hora, 502 se o GitHub falhar. */
    @ExceptionHandler(SuporteException.class)
    public ResponseEntity<Map<String, String>> tratarSuporte(SuporteException ex) {
        return ResponseEntity.status(ex.getStatus()).body(Map.of("erro", ex.getMessage()));
    }

    /** Recurso inexistente → 404 com a mensagem de negócio. */
    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<Map<String, String>> tratarNaoEncontrado(RecursoNaoEncontradoException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("erro", ex.getMessage()));
    }

    /** Bean Validation falhou → 400 listando campo e mensagem da primeira violação encontrada em cada campo. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> tratarValidacao(MethodArgumentNotValidException ex) {
        String mensagem = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .findFirst()
                .orElse("Requisição inválida");
        return ResponseEntity.badRequest().body(Map.of("erro", mensagem));
    }
}
