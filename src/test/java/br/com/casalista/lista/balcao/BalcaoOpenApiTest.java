package br.com.casalista.lista.balcao;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * A vitrine do Balcão: /v3/api-docs precisa responder e listar as rotas REST
 * que os custom connectors da família vão consumir (sem chave, de propósito).
 */
@SpringBootTest
@AutoConfigureMockMvc
class BalcaoOpenApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void openApiPublicaAsRotasDoBalcao() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Balcão da Casa — REST da Lista Inteligente"))
                .andExpect(jsonPath("$.paths['/api/casas/{casaId}/resumo']").exists())
                .andExpect(jsonPath("$.paths['/api/casas/{casaId}/agentes/propor']").exists())
                .andExpect(jsonPath("$.components.securitySchemes.CasaApiKey.name").value("X-API-Key"));
    }
}
