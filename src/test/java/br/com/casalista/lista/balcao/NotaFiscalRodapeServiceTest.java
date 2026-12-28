package br.com.casalista.lista.balcao;

import br.com.casalista.lista.dto.CriarCasaRequest;
import br.com.casalista.lista.exception.NotaFiscalException;
import br.com.casalista.lista.model.ItemDespensa;
import br.com.casalista.lista.repository.CompraImportadaRepository;
import br.com.casalista.lista.repository.ItemDespensaRepository;
import br.com.casalista.lista.service.CasaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Foto 1 (rodapé NFC-e) sem OCR: valida a chave impressa e importa os itens da
 * consulta resumida oficial. A busca HTTP é substituída por HTML fixo no formato
 * real da SEFAZ — nenhum teste depende da rede nem da nuvem da Fazenda.
 */
@SpringBootTest
@AutoConfigureMockMvc
class NotaFiscalRodapeServiceTest {

    /** Chave da Foto 1 (ilegível o QR, legível a chave) — dígito verificador confere. */
    private static final String CHAVE_FOTO1 = "35261250948371001735651510000998261007618825";
    private static final String URL_FOTO1 =
            "https://www.nfce.fazenda.sp.gov.br/NFCeConsultaPublica/Paginas/ConsultaQRCode.aspx?p="
                    + CHAVE_FOTO1 + "%7C2%7C1%7C1%7CHASHQUALQUER";

    private static final String HTML_FIXTURE = """
            <div id="u20" class="txtTopo">SUPERMERCADOS EXEMPLO LTDA.</div>
            <table id="tabResult">
              <tr id="Item + 1"><td>
                <span class="txtTit">BEB LAC CAROLIN</span>
                <span class="RCod">(Código: 78996691104515)</span><br>
                <span class="Rqtd"><strong>Qtde.:</strong>1</span>
                <span class="RUN"><strong>UN: </strong>UN</span>
                <span class="RvlUnit"><strong>Vl. Unit.:</strong> 15,89</span>
              </td><td>Vl. Total<br><span class="valor">15,89</span></td></tr>
              <tr id="Item + 2"><td>
                <span class="txtTit">CAFE MELITTA VA</span>
                <span class="RCod">(Código: 7891021006125)</span><br>
                <span class="Rqtd"><strong>Qtde.:</strong>1</span>
                <span class="RUN"><strong>UN: </strong>UN</span>
                <span class="RvlUnit"><strong>Vl. Unit.:</strong> 26,90</span>
              </td><td>Vl. Total<br><span class="valor">26,90</span></td></tr>
              <tr id="Item + 3"><td>
                <span class="txtTit">BANANA PRATA KG</span>
                <span class="RCod">(Código: 0)</span><br>
                <span class="Rqtd"><strong>Qtde.:</strong>0,830</span>
                <span class="RUN"><strong>UN: </strong>KG</span>
                <span class="RvlUnit"><strong>Vl. Unit.:</strong> 12,99</span>
              </td><td>Vl. Total<br><span class="valor">10,78</span></td></tr>
            </table>
            <div>Valor total R$: 53,57 Descontos R$: 1,70 Valor a pagar R$: 51,87</div>
            """;

    @Autowired
    private CasaService casaService;

    @Autowired
    private ItemDespensaRepository itemDespensaRepository;

    @Autowired
    private CompraImportadaRepository compraImportadaRepository;

    @Autowired
    private MockMvc mockMvc;

    /** Service com a busca trocada pelo HTML fixo (mesma estrutura da página oficial). */
    private NotaFiscalRodapeService servicoComFixture() {
        return new NotaFiscalRodapeService(casaService, itemDespensaRepository, compraImportadaRepository) {
            @Override
            protected String buscarHtml(String urlConsulta) {
                return HTML_FIXTURE;
            }
        };
    }

    @Test
    void chaveImpressaNoRodapeConfereDigitoVerificador() {
        assertThat(NotaFiscalRodapeService.digitoConfere(CHAVE_FOTO1)).isTrue();
        assertThat(NotaFiscalRodapeService.digitoConfere(
                "3526 1250 9483 7100 1735 6515 1000 0998 2610 0761 8825")).isFalse(); // com espaços não é normalizada aqui
        assertThat(NotaFiscalRodapeService.normalizarChave(
                "3526 1250 9483 7100 1735 6515 1000 0998 2610 0761 8825")).isEqualTo(CHAVE_FOTO1);
        assertThat(NotaFiscalRodapeService.digitoConfere(CHAVE_FOTO1.substring(0, 43) + "0")).isFalse();
    }

    @Test
    void parserExtraiItensDaConsultaResumida() {
        var nota = NotaFiscalRodapeService.parseHtml(HTML_FIXTURE);

        assertThat(nota.emitente()).isEqualTo("SUPERMERCADOS EXEMPLO LTDA.");
        assertThat(nota.itens()).hasSize(3);
        assertThat(nota.itens().get(0).nome()).isEqualTo("BEB LAC CAROLIN");
        assertThat(nota.itens().get(0).codigo()).isEqualTo("78996691104515");
        assertThat(nota.itens().get(2).quantidade()).isEqualByComparingTo("0.830");
        assertThat(nota.valorTotal()).isEqualByComparingTo("53.57");
        assertThat(NotaFiscalRodapeService.inferirCategoria("BEB LAC CAROLIN"))
                .isEqualTo(br.com.casalista.lista.model.CategoriaItem.LATICINIOS);
        assertThat(NotaFiscalRodapeService.inferirCategoria("BANANA PRATA KG"))
                .isEqualTo(br.com.casalista.lista.model.CategoriaItem.HORTIFRUTI);
    }

    @Test
    void importarPorUrlSomaEstoqueEPreservaAntiDuplicidade() {
        var casa = casaService.criar(new CriarCasaRequest("Casa Nota", null));
        Long casaId = casa.getId();

        // Estoque prévio da mesma bebida (para casar por código da loja)
        var existente = new ItemDespensa();
        existente.setNome("BEB LAC CAROLIN");
        existente.setQuantidade(BigDecimal.ONE);
        existente.setUnidade("un");
        existente.setCodigoExterno("78996691104515");
        existente.setCasa(casa);
        itemDespensaRepository.save(existente);

        var servico = servicoComFixture();
        var resultado = servico.importarPorUrl(casaId, URL_FOTO1);

        assertThat(resultado.chave()).isEqualTo(CHAVE_FOTO1);
        assertThat(resultado.itensAtualizadosNaDespensa()).isEqualTo(1);
        assertThat(resultado.itensCriadosNaDespensa()).isEqualTo(2);

        var bebida = itemDespensaRepository.findByCasaIdAndCodigoExterno(casaId, "78996691104515").orElseThrow();
        assertThat(bebida.getQuantidade()).isEqualByComparingTo("2"); // 1 que havia + 1 da nota
        assertThat(bebida.getUltimoPrecoUnitario()).isEqualByComparingTo("15.89");
        assertThat(bebida.getCategoria().name()).isEqualTo("LATICINIOS");

        // Segunda importação da mesma chave → 409, sem duplicar
        assertThatThrownBy(() -> servico.importarPorUrl(casaId, URL_FOTO1))
                .isInstanceOf(NotaFiscalException.class)
                .hasMessageContaining("ja foi importada");
    }

    @Test
    void endpointValidarChaveAceitaNumerosImpressosComEspacos() throws Exception {
        var casa = casaService.criar(new CriarCasaRequest("Casa Chave", null));

        mockMvc.perform(post("/api/casas/{casaId}/notas/validar-chave", casa.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"chave\":\"3526 1250 9483 7100 1735 6515 1000 0998 2610 0761 8825\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.chaveNormalizada").value(CHAVE_FOTO1))
                .andExpect(jsonPath("$.valida").value(true));
    }
}
