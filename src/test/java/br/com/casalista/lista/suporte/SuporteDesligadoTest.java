package br.com.casalista.lista.suporte;

import br.com.casalista.lista.dto.CriarCasaRequest;
import br.com.casalista.lista.dto.CriarMoradorRequest;
import br.com.casalista.lista.service.CasaService;
import br.com.casalista.lista.service.MoradorService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Sem SUPORTE_GITHUB_TOKEN o suporte falha fechado (503) e nunca chega a falar com o GitHub. */
@SpringBootTest(properties = "app.suporte.github-token=")
@AutoConfigureMockMvc
class SuporteDesligadoTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private CasaService casaService;
    @Autowired
    private MoradorService moradorService;

    @Test
    void semTokenRetorna503() throws Exception {
        var casa = casaService.criar(new CriarCasaRequest("Casa Sem Token", new BigDecimal("1")));
        var morador = moradorService.criar(casa.getId(), new CriarMoradorRequest("Ana", List.of()));
        mockMvc.perform(post("/api/casas/{id}/suporte", casa.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"moradorId":%d,"tipo":"DUVIDA","relato":"teste","confirmadoPeloMorador":true}"""
                                .formatted(morador.getId())))
                .andExpect(status().isServiceUnavailable());
    }
}
