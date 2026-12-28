package br.com.casalista.lista.controller;

import br.com.casalista.lista.dto.AtualizarDescricaoProdutoRequest;
import br.com.casalista.lista.dto.CriarItemRequest;
import br.com.casalista.lista.dto.ItemDespensaResponse;
import br.com.casalista.lista.service.ItemDespensaService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * Despensa da casa. Na Sprint 2, é daqui que sai a sugestão automática
 * de reposição ("o arroz está quase acabando, adiciono à lista?").
 */
@RestController
@RequestMapping("/api/casas/{casaId}/despensa")
public class ItemDespensaController {

    private final ItemDespensaService itemDespensaService;

    public ItemDespensaController(ItemDespensaService itemDespensaService) {
        this.itemDespensaService = itemDespensaService;
    }

    @PostMapping
    public ItemDespensaResponse adicionar(@PathVariable Long casaId,
                                          @Valid @RequestBody CriarItemRequest request) {
        return ItemDespensaResponse.de(itemDespensaService.adicionar(casaId, request));
    }

    @GetMapping
    public List<ItemDespensaResponse> listar(@PathVariable Long casaId) {
        return itemDespensaService.listar(casaId).stream().map(ItemDespensaResponse::de).toList();
    }

    /** Atualiza o estoque: PATCH /api/casas/1/despensa/5 {"quantidade": 0} */
    @PatchMapping("/{itemId}")
    public ItemDespensaResponse atualizarQuantidade(@PathVariable Long itemId,
                                                    @RequestBody AtualizarQuantidadeRequest request) {
        return ItemDespensaResponse.de(itemDespensaService.atualizarQuantidade(itemId, request.quantidade()));
    }

    /**
     * Registra a "Última Descrição do Produto" (Sprint 9): texto + status + fonte,
     * em nome de um morador. É por aqui que o Muse de cada um mantém a ficha viva.
     */
    @PatchMapping("/{itemId}/descricao")
    public ItemDespensaResponse atualizarDescricao(@PathVariable Long casaId,
                                                   @PathVariable Long itemId,
                                                   @Valid @RequestBody AtualizarDescricaoProdutoRequest request) {
        return ItemDespensaResponse.de(itemDespensaService.atualizarDescricao(casaId, itemId, request));
    }

    /** Corpo do PATCH de estoque. */
    public record AtualizarQuantidadeRequest(BigDecimal quantidade) {
    }
}
