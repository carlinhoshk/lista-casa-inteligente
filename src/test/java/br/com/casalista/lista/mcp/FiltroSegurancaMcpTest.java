package br.com.casalista.lista.mcp;

import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes do cadeado do /mcp: sem chave configurada falha fechado (503);
 * sem/com chave errada → 401; Bearer ou X-API-Key certos liberam; REST não é filtrado.
 */
class FiltroSegurancaMcpTest {

    private MockHttpServletRequest requestMcp() {
        var request = new MockHttpServletRequest();
        request.setRequestURI("/mcp");
        return request;
    }

    private FilterChain cadeiaQueMarca(AtomicBoolean chamada) {
        return (req, res) -> chamada.set(true);
    }

    @Test
    void semChaveConfiguradaResponde503EFalhaFechado() throws Exception {
        var filtro = new FiltroSegurancaMcp("");
        var response = new MockHttpServletResponse();
        var chamada = new AtomicBoolean(false);

        filtro.doFilter(requestMcp(), response, cadeiaQueMarca(chamada));

        assertThat(response.getStatus()).isEqualTo(503);
        assertThat(chamada.get()).isFalse();
    }

    @Test
    void semChaveOuComChaveErradaResponde401() throws Exception {
        var filtro = new FiltroSegurancaMcp("segredo");

        var semChave = new MockHttpServletResponse();
        filtro.doFilter(requestMcp(), semChave, cadeiaQueMarca(new AtomicBoolean()));
        assertThat(semChave.getStatus()).isEqualTo(401);

        var errada = requestMcp();
        errada.addHeader("Authorization", "Bearer errada");
        var responseErrada = new MockHttpServletResponse();
        filtro.doFilter(errada, responseErrada, cadeiaQueMarca(new AtomicBoolean()));
        assertThat(responseErrada.getStatus()).isEqualTo(401);
    }

    @Test
    void bearerOuXApiKeyCorretosLiberam() throws Exception {
        var filtro = new FiltroSegurancaMcp("segredo");

        var bearer = requestMcp();
        bearer.addHeader("Authorization", "Bearer segredo");
        var chamadaBearer = new AtomicBoolean(false);
        filtro.doFilter(bearer, new MockHttpServletResponse(), cadeiaQueMarca(chamadaBearer));
        assertThat(chamadaBearer.get()).isTrue();

        var xApiKey = requestMcp();
        xApiKey.addHeader("X-API-Key", "segredo");
        var chamadaX = new AtomicBoolean(false);
        filtro.doFilter(xApiKey, new MockHttpServletResponse(), cadeiaQueMarca(chamadaX));
        assertThat(chamadaX.get()).isTrue();
    }
}
