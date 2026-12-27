package br.com.casalista.lista.mcp;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/**
 * Verificação de posse do host exigida pelo Muse Connector Platform (Sprint 6).
 *
 * <p>Ao submeter um connector MCP, o portal gera um token hexadecimal e espera
 * lê-lo em {@code GET /.well-known/muse-challenge/<token>} com corpo texto puro
 * {@code muse-challenge=<token>} (HTTP 200, sem redirect — verificado com curl
 * na observação do portal). Este controller serve exatamente isso, e só quando
 * {@code MUSE_CHALLENGE_TOKEN} está configurado com o token emitido.</p>
 *
 * <p>É público de propósito (o portal não manda chave nenhuma nesta chamada) e
 * separado do {@code /mcp}: o filtro de API key nem se aplica a este caminho.
 * Tokens errados ou não configurados recebem 404 — nada vaza sobre a configuração.</p>
 */
@RestController
@Profile("mcp")
public class DesafioMuseController {

    private final String tokenEsperado;

    public DesafioMuseController(@Value("${app.mcp.challenge-token:}") String tokenEsperado) {
        this.tokenEsperado = tokenEsperado;
    }

    @GetMapping(value = "/.well-known/muse-challenge/{token}", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> desafiar(@PathVariable String token) {
        boolean confere = tokenEsperado != null && !tokenEsperado.isBlank()
                && tokenEsperado.equals(token)
                && token.matches("[0-9a-f]{64}");
        if (!confere) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok("muse-challenge=" + token + "\n");
    }
}
