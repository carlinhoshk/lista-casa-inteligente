package br.com.casalista.lista.suporte;

import br.com.casalista.lista.dto.CriarCasaRequest;
import br.com.casalista.lista.dto.CriarMoradorRequest;
import br.com.casalista.lista.service.CasaService;
import br.com.casalista.lista.service.MoradorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Suporte via Balcão REST com o GitHub substituído por um dublê: confere a issue que
 * seria criada (marca de origem Muse, labels, sanitização) e as regras de recusa.
 */
@SpringBootTest(properties = {"app.suporte.github-token=token-de-teste", "app.suporte.limite-por-hora=3"})
@AutoConfigureMockMvc
class SuporteApiTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private CasaService casaService;
    @Autowired
    private MoradorService moradorService;

    @MockitoBean
    private GitHubIssues gitHub;

    private Long casaId;
    private Long moradorId;

    @BeforeEach
    void prepara() {
        var casa = casaService.criar(new CriarCasaRequest("Casa Suporte", new BigDecimal("100")));
        casaId = casa.getId();
        moradorId = moradorService.criar(casaId, new CriarMoradorRequest("Maria", List.of())).getId();
        when(gitHub.criar(any(), any(), any()))
                .thenReturn(new GitHubIssues.IssueCriada(42, "https://github.com/x/y/issues/42"));
    }

    private String corpo(String relato, boolean confirmado) {
        return """
                {"moradorId":%d,"tipo":"BUG","gravidade":"ALTA","relato":"%s",
                 "contexto":"adicionar item","confirmadoPeloMorador":%s}
                """.formatted(moradorId, relato, confirmado);
    }

    @Test
    void chamadoViraIssueMarcadaComoCriadaPeloMuse() throws Exception {
        mockMvc.perform(post("/api/casas/{id}/suporte", casaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo("Leite entrou duas vezes", true)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.numero").value(42))
                .andExpect(jsonPath("$.url").value("https://github.com/x/y/issues/42"));

        var titulo = ArgumentCaptor.forClass(String.class);
        var texto = ArgumentCaptor.forClass(String.class);
        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<String>> labels = ArgumentCaptor.forClass(List.class);
        verify(gitHub).criar(titulo.capture(), texto.capture(), labels.capture());

        assertThat(titulo.getValue()).startsWith("[Muse] ").contains("Leite entrou duas vezes");
        assertThat(texto.getValue()).contains("Chamado criado pelo Muse").contains("Maria").contains("> Leite entrou");
        assertThat(labels.getValue()).containsExactlyInAnyOrder(
                "suporte", "origem:muse", "bug", "gravidade:alta");
    }

    @Test
    void mencoesSaoNeutralizadasParaNaoNotificarNinguem() throws Exception {
        mockMvc.perform(post("/api/casas/{id}/suporte", casaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo("ola @carlinhoshk resolva isso", true)))
                .andExpect(status().isCreated());

        var texto = ArgumentCaptor.forClass(String.class);
        verify(gitHub).criar(any(), texto.capture(), any());
        assertThat(texto.getValue()).doesNotContain("@carlinhoshk").contains("@\u200Bcarlinhoshk");
    }

    @Test
    void semConfirmacaoDoMoradorNaoEnvia() throws Exception {
        mockMvc.perform(post("/api/casas/{id}/suporte", casaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo("sem confirmar", false)))
                .andExpect(status().isBadRequest());
        verify(gitHub, never()).criar(any(), any(), any());
    }

    @Test
    void moradorDeOutraCasaOuInexistenteRetorna404() throws Exception {
        mockMvc.perform(post("/api/casas/{id}/suporte", casaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"moradorId":999999,"tipo":"BUG","relato":"x","confirmadoPeloMorador":true}"""))
                .andExpect(status().isNotFound());
        verify(gitHub, never()).criar(any(), any(), any());
    }

    @Test
    void relatoGrandeDemaisERecusado() throws Exception {
        mockMvc.perform(post("/api/casas/{id}/suporte", casaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo("a".repeat(1001), true)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void limitePorHoraBloqueiaOExcesso() throws Exception {
        for (int i = 0; i < 3; i++) {
            mockMvc.perform(post("/api/casas/{id}/suporte", casaId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(corpo("chamado " + i, true)))
                    .andExpect(status().isCreated());
        }
        mockMvc.perform(post("/api/casas/{id}/suporte", casaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo("chamado extra", true)))
                .andExpect(status().isTooManyRequests());
    }
}
