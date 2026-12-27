package br.com.casalista.lista.service;

import br.com.casalista.lista.dto.CriarCasaRequest;
import br.com.casalista.lista.dto.CriarItemRequest;
import br.com.casalista.lista.dto.CriarMoradorRequest;
import br.com.casalista.lista.dto.ProporItemRequest;
import br.com.casalista.lista.model.CategoriaItem;
import br.com.casalista.lista.model.TipoRestricao;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes da inteligência sem IA externa (Sprint 2): estimativa/orçamento,
 * ordem de corredores, sugestão de reposição e negociação entre agentes.
 */
@SpringBootTest
class InteligenciaListaTest {

    @Autowired
    private CasaService casaService;

    @Autowired
    private MoradorService moradorService;

    @Autowired
    private ItemListaService itemListaService;

    @Autowired
    private ItemDespensaService itemDespensaService;

    @Autowired
    private DespensaService despensaService;

    @Autowired
    private ResumoService resumoService;

    @Autowired
    private AgenteNegociacaoService agenteNegociacaoService;

    @Test
    void resumoSomaPendentesComPrecoEComparaComOrcamento() {
        var casa = casaService.criar(new CriarCasaRequest("Casa Resumo", new BigDecimal("100.00")));
        Long casaId = casa.getId();

        itemListaService.adicionar(casaId, null, new CriarItemRequest(
                "Leite", new BigDecimal("2"), "L", CategoriaItem.LATICINIOS, new BigDecimal("5.50"), null));
        itemListaService.adicionar(casaId, null, new CriarItemRequest(
                "Detergente", BigDecimal.ONE, "un", CategoriaItem.LIMPEZA, null, null)); // sem preço

        var resumo = resumoService.resumir(casaId);

        assertThat(resumo.totalItensPendentes()).isEqualTo(2);
        assertThat(resumo.itensSemPrecoEstimado()).isEqualTo(1);
        assertThat(resumo.totalEstimado()).isEqualByComparingTo("11.00"); // 2 x 5,50
        assertThat(resumo.dentroDoOrcamento()).isTrue();
    }

    @Test
    void listaOrdenadaRespeitaOrdemDosCorredores() {
        var casa = casaService.criar(new CriarCasaRequest("Casa Corredores", null));
        Long casaId = casa.getId();

        // Adiciona limpeza ANTES do hortifrúti de propósito: a ordenação deve inverter.
        itemListaService.adicionar(casaId, null, new CriarItemRequest(
                "Sabão em pó", BigDecimal.ONE, "caixa", CategoriaItem.LIMPEZA, null, null));
        itemListaService.adicionar(casaId, null, new CriarItemRequest(
                "Maçã", new BigDecimal("6"), "un", CategoriaItem.HORTIFRUTI, null, null));

        var grupos = resumoService.listarOrdenadoPorCorredor(casaId);

        assertThat(grupos).extracting(g -> g.categoria())
                .containsExactly("HORTIFRUTI", "LIMPEZA");
    }

    @Test
    void despensaAbaixoDoMinimoViraSugestaoDeReposicao() {
        var casa = casaService.criar(new CriarCasaRequest("Casa Despensa", null));
        Long casaId = casa.getId();

        // Arroz acabando (1 < mínimo 2) → sugestão. Feijão ok (5 >= 2) → sem sugestão.
        itemDespensaService.adicionar(casaId, new CriarItemRequest(
                "Arroz", BigDecimal.ONE, "kg", CategoriaItem.MERCEARIA, null, new BigDecimal("2")));
        itemDespensaService.adicionar(casaId, new CriarItemRequest(
                "Feijão", new BigDecimal("5"), "kg", CategoriaItem.MERCEARIA, null, new BigDecimal("2")));

        var sugestoes = despensaService.sugerirReposicao(casaId);
        assertThat(sugestoes).hasSize(1);
        assertThat(sugestoes.get(0).nome()).isEqualTo("Arroz");

        // Confirmar a sugestão coloca o arroz (qtd. mínima) na lista...
        var adicionado = despensaService.adicionarSugestao(casaId, sugestoes.get(0).itemDespensaId());
        assertThat(adicionado.nome()).isEqualTo("Arroz");

        // ...e aí ele sai das sugestões (já está na lista).
        assertThat(despensaService.sugerirReposicao(casaId)).isEmpty();
    }

    @Test
    void negociacaoBarraItemIncompativelSemRevelarMotivoPrivado() {
        var casa = casaService.criar(new CriarCasaRequest("Casa Negociação", null));
        Long casaId = casa.getId();

        var maria = moradorService.criar(casaId, new CriarMoradorRequest("Maria",
                List.of(new CriarMoradorRequest.RestricaoRequest(TipoRestricao.GLUTEN, "doença celíaca"))));
        var joao = moradorService.criar(casaId, new CriarMoradorRequest("João", List.of()));

        // O agente do João propõe pão; o agente da Maria barra por causa do glúten.
        var resultado = agenteNegociacaoService.proporItem(casaId, new ProporItemRequest(
                joao.getId(), "Pão de forma", BigDecimal.ONE, "pacote", CategoriaItem.MERCEARIA, null));

        assertThat(resultado.aceito()).isFalse();
        assertThat(resultado.conflitos()).hasSize(1);
        assertThat(resultado.conflitos().get(0).morador()).isEqualTo("Maria");
        assertThat(resultado.conflitos().get(0).restricaoPublica()).isEqualTo("sem glúten");
        assertThat(resultado.conflitos().get(0).alternativaSugerida())
                .isEqualTo("Pão de forma (versão sem glúten)");

        // O motivo PRIVADO não pode aparecer em lugar nenhum da resposta.
        assertThat(resultado.toString()).doesNotContain("celíaca");

        // E o item barrado NÃO entrou na lista.
        assertThat(itemListaService.listarPendentes(casaId)).isEmpty();

        // Já um item compatível proposto pela própria Maria é aceito.
        var aceito = agenteNegociacaoService.proporItem(casaId, new ProporItemRequest(
                maria.getId(), "Arroz integral", BigDecimal.ONE, "kg", CategoriaItem.MERCEARIA, null));
        assertThat(aceito.aceito()).isTrue();
        assertThat(itemListaService.listarPendentes(casaId)).hasSize(1);
    }
}
