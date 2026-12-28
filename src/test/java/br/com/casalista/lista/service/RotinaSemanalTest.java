package br.com.casalista.lista.service;

import br.com.casalista.lista.dto.AtualizarDescricaoProdutoRequest;
import br.com.casalista.lista.dto.CriarCasaRequest;
import br.com.casalista.lista.dto.CriarItemRequest;
import br.com.casalista.lista.dto.CriarMoradorRequest;
import br.com.casalista.lista.model.CategoriaItem;
import br.com.casalista.lista.model.FonteDescricao;
import br.com.casalista.lista.model.StatusProduto;
import br.com.casalista.lista.repository.ItemDespensaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Sprint 9: Última Descrição do Produto + fila semanal calculada na leitura.
 * O servidor não acorda o Muse — a rotina é a fila que o Muse consome ao conversar.
 */
@SpringBootTest
@AutoConfigureMockMvc
class RotinaSemanalTest {

    @Autowired
    private CasaService casaService;

    @Autowired
    private MoradorService moradorService;

    @Autowired
    private ItemDespensaService itemDespensaService;

    @Autowired
    private ItemDespensaRepository itemDespensaRepository;

    @Autowired
    private ResumoService resumoService;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void rotinaPriorizaVencendoQuaseAcabandoESemDescricao() {
        var casa = casaService.criar(new CriarCasaRequest("Casa Rotina", null));
        Long casaId = casa.getId();
        var maria = moradorService.criar(casaId, new CriarMoradorRequest("Maria", List.of()));

        // Leite: vence em 2 dias (prioridade 1)
        var leite = itemDespensaService.adicionar(casaId, new CriarItemRequest(
                "Leite", new BigDecimal("2"), "L", CategoriaItem.LATICINIOS, null, null));
        var leiteSalvo = itemDespensaRepository.findById(leite.getId()).orElseThrow();
        leiteSalvo.setValidade(LocalDate.now().plusDays(2));
        itemDespensaRepository.save(leiteSalvo);

        // Café: metade, quase acabando, consumo 0,1/dia → ~10 dias (prioridade 2)
        var cafe = itemDespensaService.adicionar(casaId, new CriarItemRequest(
                "Café", BigDecimal.ONE, "pacote", CategoriaItem.MERCEARIA, null, null));
        itemDespensaService.atualizarDescricao(casaId, cafe.getId(), new AtualizarDescricaoProdutoRequest(
                maria.getId(), "metade do pacote, no armário alto", StatusProduto.QUASE_ACABANDO,
                FonteDescricao.FALA_USUARIO, BigDecimal.ONE, new BigDecimal("0.1"), null));

        // Detergente: nunca descrito (prioridade 4)
        itemDespensaService.adicionar(casaId, new CriarItemRequest(
                "Detergente", BigDecimal.ONE, "un", CategoriaItem.LIMPEZA, null, null));

        // Arroz: descrito agora e cheio → fora da fila
        var arroz = itemDespensaService.adicionar(casaId, new CriarItemRequest(
                "Arroz", new BigDecimal("5"), "kg", CategoriaItem.MERCEARIA, null, new BigDecimal("1")));
        itemDespensaService.atualizarDescricao(casaId, arroz.getId(), new AtualizarDescricaoProdutoRequest(
                maria.getId(), "cheio, pote fechado", StatusProduto.CHEIO,
                FonteDescricao.FOTO_ARMARIO, new BigDecimal("5"), null, null));

        var fila = resumoService.listarRotinaSemanal(casaId);

        assertThat(fila).extracting(i -> i.nome())
                .containsExactly("Leite", "Café", "Detergente");
        assertThat(fila.get(0).prioridade()).isEqualTo(1);
        assertThat(fila.get(0).diasParaVencer()).isEqualTo(2);
        assertThat(fila.get(1).diasEstimadosRestantes()).isEqualByComparingTo("10.0");
        assertThat(fila.get(1).ultimaDescricao()).contains("metade do pacote");
        assertThat(fila.get(1).descricaoPor()).isEqualTo("Maria");
    }

    @Test
    void patchDescricaoPelaApiRegistraFichaDoProduto() throws Exception {
        var casa = casaService.criar(new CriarCasaRequest("Casa API Rotina", null));
        Long casaId = casa.getId();
        var item = itemDespensaService.adicionar(casaId, new CriarItemRequest(
                "Shampoo", BigDecimal.ONE, "un", CategoriaItem.HIGIENE, null, null));

        mockMvc.perform(patch("/api/casas/{casaId}/despensa/{itemId}/descricao", casaId, item.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"texto":"quase acabando, frasco na bancada","status":"QUASE_ACABANDO","fonte":"FOTO_GELADEIRA"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ultimaDescricao").value("quase acabando, frasco na bancada"))
                .andExpect(jsonPath("$.statusProduto").value("QUASE_ACABANDO"))
                .andExpect(jsonPath("$.descricaoFonte").value("FOTO_GELADEIRA"));
    }
}
