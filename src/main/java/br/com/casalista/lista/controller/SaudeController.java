package br.com.casalista.lista.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Endpoint de saúde simples: GET /api/saude
 *
 * <p>Serve como "prova de vida" da aplicação na VM Oracle:
 * se responde, a JVM subiu, o Tomcat está no ar e o H2 abriu o arquivo de dados.
 * Também é o endereço usado pelo HEALTHCHECK do Dockerfile (Sprint 4).</p>
 */
@RestController
public class SaudeController {

    @GetMapping("/api/saude")
    public Map<String, String> saude() {
        return Map.of(
                "status", "OK",
                "aplicacao", "lista-casa-inteligente"
        );
    }
}
