package br.com.casalista.lista.mcp;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * O desafio do portal precisa de corpo texto puro exato e silêncio (404) para
 * qualquer token diferente do configurado — inclusive com a chave/env zerada.
 */
class DesafioMuseControllerTest {

    private static final String TOKEN = "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";

    @Test
    void tokenCorretoDevolveTextoPuroEsperado() {
        var resposta = new DesafioMuseController(TOKEN).desafiar(TOKEN);

        assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(resposta.getBody()).isEqualTo("muse-challenge=" + TOKEN + "\n");
    }

    @Test
    void tokenErradoOuAusenciaDeConfiguracaoDevolve404() {
        assertThat(new DesafioMuseController(TOKEN).desafiar("outro-token").getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(new DesafioMuseController("").desafiar(TOKEN).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }
}
