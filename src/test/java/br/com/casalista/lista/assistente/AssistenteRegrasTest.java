package br.com.casalista.lista.assistente;

import br.com.casalista.lista.dto.CriarCasaRequest;
import br.com.casalista.lista.service.CasaService;
import br.com.casalista.lista.service.ItemListaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testa o assistente por regras (modo padrão, sem IA externa):
 * perguntas de resumo e o comando "adicionar <item>".
 */
@SpringBootTest
class AssistenteRegrasTest {

    @Autowired
    private AssistenteCasa assistente;

    @Autowired
    private CasaService casaService;

    @Autowired
    private ItemListaService itemListaService;

    @Test
    void modoPadraoEhRegrasSemChaveDeIa() {
        assertThat(assistente.modo()).isEqualTo("regras");
    }

    @Test
    void respondeResumoEAdicionaItemPorComando() {
        var casa = casaService.criar(new CriarCasaRequest("Casa Assistente", new BigDecimal("200.00")));
        Long casaId = casa.getId();

        // Pergunta sobre o total (casa vazia → R$ 0.00)
        String resumo = assistente.responder(casaId, "quanto custa a lista?");
        assertThat(resumo).contains("0.00");

        // Comando de adição entra na lista de verdade
        String confirmacao = assistente.responder(casaId, "adicionar Café");
        assertThat(confirmacao).contains("Café");
        assertThat(itemListaService.listarPendentes(casaId))
                .extracting(i -> i.getNome()).contains("Café");

        // Texto desconhecido cai na ajuda, sem exceção
        assertThat(assistente.responder(casaId, "blabla")).contains("Não entendi");
    }
}
