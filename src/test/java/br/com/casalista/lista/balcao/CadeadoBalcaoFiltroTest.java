package br.com.casalista.lista.balcao;

import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes do Cadeado do Balcão (REST): falha fechada em prod sem chave,
 * dev local liberado sem chave, 401 para chave errada e passagem com a certa.
 */
class CadeadoBalcaoFiltroTest {

    private MockHttpServletRequest requestApi() {
        var request = new MockHttpServletRequest();
        request.setRequestURI("/api/casas/1/resumo");
        return request;
    }

    private FilterChain cadeiaQueMarca(AtomicBoolean chamada) {
        return (req, res) -> chamada.set(true);
    }

    @Test
    void prodSemChaveConfiguradaResponde503() throws Exception {
        var filtro = new CadeadoBalcaoFiltro("", "prod,mcp");
        var response = new MockHttpServletResponse();
        var chamada = new AtomicBoolean(false);

        filtro.doFilter(requestApi(), response, cadeiaQueMarca(chamada));

        assertThat(response.getStatus()).isEqualTo(503);
        assertThat(chamada.get()).isFalse();
    }

    @Test
    void devSemChaveLiberaParaNaoTravarTestesLocais() throws Exception {
        var filtro = new CadeadoBalcaoFiltro("", "");
        var chamada = new AtomicBoolean(false);

        filtro.doFilter(requestApi(), new MockHttpServletResponse(), cadeiaQueMarca(chamada));

        assertThat(chamada.get()).isTrue();
    }

    @Test
    void chaveErrada401EChaveCertaLibera() throws Exception {
        var filtro = new CadeadoBalcaoFiltro("segredo-da-casa", "prod");

        var semChave = new MockHttpServletResponse();
        filtro.doFilter(requestApi(), semChave, cadeiaQueMarca(new AtomicBoolean()));
        assertThat(semChave.getStatus()).isEqualTo(401);

        var certa = requestApi();
        certa.addHeader("X-API-Key", "segredo-da-casa");
        var chamada = new AtomicBoolean(false);
        filtro.doFilter(certa, new MockHttpServletResponse(), cadeiaQueMarca(chamada));
        assertThat(chamada.get()).isTrue();

        var bearer = requestApi();
        bearer.addHeader("Authorization", "Bearer segredo-da-casa");
        var chamadaBearer = new AtomicBoolean(false);
        filtro.doFilter(bearer, new MockHttpServletResponse(), cadeiaQueMarca(chamadaBearer));
        assertThat(chamadaBearer.get()).isTrue();
    }
}
