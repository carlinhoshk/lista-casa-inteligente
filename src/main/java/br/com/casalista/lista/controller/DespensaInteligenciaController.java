package br.com.casalista.lista.controller;

import br.com.casalista.lista.dto.ItemListaResponse;
import br.com.casalista.lista.dto.SugestaoReposicaoResponse;
import br.com.casalista.lista.service.DespensaService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Sugestões de reposição da despensa (Sprint 2).
 * GET  .../despensa/sugestoes                 -> o que está acabando e não está na lista
 * POST .../despensa/sugestoes/{itemId}/adicionar -> confirma e adiciona à lista
 */
@RestController
@RequestMapping("/api/casas/{casaId}/despensa")
public class DespensaInteligenciaController {

    private final DespensaService despensaService;

    public DespensaInteligenciaController(DespensaService despensaService) {
        this.despensaService = despensaService;
    }

    @GetMapping("/sugestoes")
    public List<SugestaoReposicaoResponse> sugestoes(@PathVariable Long casaId) {
        return despensaService.sugerirReposicao(casaId);
    }

    @PostMapping("/sugestoes/{itemDespensaId}/adicionar")
    public ItemListaResponse adicionar(@PathVariable Long casaId,
                                       @PathVariable Long itemDespensaId) {
        return despensaService.adicionarSugestao(casaId, itemDespensaId);
    }
}
