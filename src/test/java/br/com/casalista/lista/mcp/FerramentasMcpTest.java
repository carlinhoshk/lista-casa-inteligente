package br.com.casalista.lista.mcp;

import br.com.casalista.lista.dto.CriarCasaRequest;
import br.com.casalista.lista.dto.CriarMoradorRequest;
import br.com.casalista.lista.model.TipoRestricao;
import br.com.casalista.lista.service.CasaService;
import br.com.casalista.lista.service.MoradorService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import br.com.casalista.lista.suporte.GitHubIssues;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testa a camada MCP diretamente pelas tools (a conversa de protocolo é exercitada
 * no smoke test com curl contra o servidor real — ver DEPLOY.md).
 * Garante: perfil sobe, tools delegam para os services e o motivo privado não vaza.
 */
@SpringBootTest(properties = {"app.mcp.api-key=chave-de-teste", "app.suporte.github-token=token-de-teste"})
@ActiveProfiles("mcp")
class FerramentasMcpTest {

    @Autowired
    private CasaMcpFerramentas ferramentas;

    @Autowired
    private CasaService casaService;

    @Autowired
    private MoradorService moradorService;

    @MockitoBean
    private GitHubIssues gitHub;

    @Test
    void toolAbrirChamadoSuporteDevolveOLinkDaIssue() {
        when(gitHub.criar(any(), any(), any()))
                .thenReturn(new GitHubIssues.IssueCriada(7, "https://github.com/x/y/issues/7"));
        var casa = casaService.criar(new CriarCasaRequest("Casa Chamado", new BigDecimal("10")));
        var morador = moradorService.criar(casa.getId(), new CriarMoradorRequest("Bia", List.of()));

        String resposta = ferramentas.abrirChamadoSuporte(casa.getId(), morador.getId(),
                "bug", "Muse errou a lista", null, null, true);

        assertThat(resposta).contains("#7").contains("issues/7");
        assertThatThrownBy(() -> ferramentas.abrirChamadoSuporte(casa.getId(), morador.getId(),
                "reclamacao", "x", null, null, true))
                .hasMessageContaining("tipo invalido");
    }

    @Test
    void toolsDeResumoAdicaoENegociacao() {
        var casa = casaService.criar(new CriarCasaRequest("Casa MCP", new BigDecimal("500")));
        Long casaId = casa.getId();

        var maria = moradorService.criar(casaId, new CriarMoradorRequest("Maria",
                List.of(new CriarMoradorRequest.RestricaoRequest(TipoRestricao.GLUTEN, "doença celíaca"))));
        var joao = moradorService.criar(casaId, new CriarMoradorRequest("João", List.of()));

        // resumo inicial zerado
        assertThat(ferramentas.getResumoLista(casaId)).contains("pendentes=0");

        // adicionar pela tool entra na lista
        String adicionado = ferramentas.adicionarItemLista(
                casaId, joao.getId(), "Leite", new BigDecimal("2"), "L", "LATICINIOS", new BigDecimal("5.50"));
        assertThat(adicionado).contains("nome=Leite");
        assertThat(ferramentas.getResumoLista(casaId))
                .contains("pendentes=1").contains("totalEstimado=11.00");

        // negociação: pão do João é barrado pela restrição pública da Maria, sem vazar o motivo
        String negociacao = ferramentas.proporItemNegociado(
                casaId, joao.getId(), "Pão de forma", BigDecimal.ONE, "pacote", "MERCEARIA", null);
        assertThat(negociacao).contains("BARRADO").contains("sem glúten")
                .contains("versão sem glúten").doesNotContain("celíaca");

        // despensa abaixo do mínimo vira sugestão
        ferramentas.adicionarItemDespensa(casaId, "Arroz", BigDecimal.ONE, "kg", "MERCEARIA", new BigDecimal("3"));
        assertThat(ferramentas.sugerirReposicao(casaId)).contains("nome=Arroz");

        // categoria inválida vira erro legível, não stack trace opaco para o agente
        try {
            ferramentas.adicionarItemLista(casaId, null, "X", null, null, "INEXISTENTE", null);
            throw new AssertionError("esperava IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage()).contains("HORTIFRUTI");
        }
    }
}
