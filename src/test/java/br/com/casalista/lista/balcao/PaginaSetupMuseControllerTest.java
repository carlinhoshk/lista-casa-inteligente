package br.com.casalista.lista.balcao;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * A página do QR Code: pública, sem chave embutida e com o prompt copiável.
 */
@SpringBootTest
@AutoConfigureMockMvc
class PaginaSetupMuseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void paginaDeSetupRespondeComPromptERotina() throws Exception {
        mockMvc.perform(get("/setup-muse"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("rotina da casa")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("QUASE_ACABANDO")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("/v3/api-docs")));
    }
}
