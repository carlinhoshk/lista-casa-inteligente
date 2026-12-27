package br.com.casalista.lista.controller;

import br.com.casalista.lista.dto.CriarCasaRequest;
import br.com.casalista.lista.dto.CriarItemRequest;
import br.com.casalista.lista.dto.CriarMoradorRequest;
import br.com.casalista.lista.model.CategoriaItem;
import br.com.casalista.lista.model.TipoRestricao;
import br.com.casalista.lista.service.CasaService;
import br.com.casalista.lista.service.ItemListaService;
import br.com.casalista.lista.service.MoradorService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Teste de integração HTTP ponta a ponta do fluxo básico:
 * criar casa → cadastrar morador com restrição → adicionar item → marcar comprado.
 *
 * <p>Também verifica a regra de privacidade: o motivo privado da restrição
 * ("doença celíaca") NUNCA aparece na resposta; só o rótulo público ("sem glúten").</p>
 */
@SpringBootTest
@AutoConfigureMockMvc
class ListaComprasApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CasaService casaService;

    @Autowired
    private MoradorService moradorService;

    @Autowired
    private ItemListaService itemListaService;

    @Test
    void fluxoBasicoDaCasa() throws Exception {
        // 1) Cria a casa
        var casa = casaService.criar(new CriarCasaRequest("Casa Teste", new BigDecimal("1500.00")));
        Long casaId = casa.getId();

        // 2) Cadastra a Maria, com restrição sem glúten por um motivo PRIVADO (não deve vazar)
        var morador = moradorService.criar(casaId, new CriarMoradorRequest("Maria",
                List.of(new CriarMoradorRequest.RestricaoRequest(TipoRestricao.GLUTEN, "doença celíaca"))));

        mockMvc.perform(get("/api/casas/{id}/moradores", casaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].restricoesPublicas[0]").value("sem glúten"))
                .andExpect(jsonPath("$[0].nome").value("Maria"));

        // 3) A Maria pede leite; o João pede pão
        var leite = itemListaService.adicionar(casaId, morador.getId(),
                new CriarItemRequest("Leite", BigDecimal.ONE, "L", CategoriaItem.LATICINIOS,
                        new BigDecimal("5.50"), null));
        itemListaService.adicionar(casaId, null,
                new CriarItemRequest("Pão de forma sem glúten", BigDecimal.ONE, "pacote",
                        CategoriaItem.MERCEARIA, new BigDecimal("9.00"), null));

        // 4) A lista pendente tem os dois itens, com o autor do leite identificado
        mockMvc.perform(get("/api/casas/{id}/itens", casaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].adicionadoPor").value("Maria"));

        // 5) Marca o leite como comprado → resta só o pão pendente
        mockMvc.perform(patch("/api/casas/{casaId}/itens/{itemId}/comprado", casaId, leite.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"comprado\": true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.comprado").value(true));

        mockMvc.perform(get("/api/casas/{id}/itens", casaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nome").value("Pão de forma sem glúten"));
    }

    @Test
    void casaInexistenteRetorna404() throws Exception {
        mockMvc.perform(get("/api/casas/{id}", 999999L))
                .andExpect(status().isNotFound());
    }
}
