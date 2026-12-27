package br.com.casalista.lista.controller;

import br.com.casalista.lista.dto.CriarItemRequest;
import br.com.casalista.lista.dto.ItemListaResponse;
import br.com.casalista.lista.dto.MarcarCompradoRequest;
import br.com.casalista.lista.service.ItemListaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Lista de compras da casa.
 * O parâmetro opcional ?moradorId= registra QUEM pediu o item (útil na negociação).
 */
@RestController
@RequestMapping("/api/casas/{casaId}/itens")
public class ItemListaController {

    private final ItemListaService itemListaService;

    public ItemListaController(ItemListaService itemListaService) {
        this.itemListaService = itemListaService;
    }

    @PostMapping
    public ItemListaResponse adicionar(@PathVariable Long casaId,
                                       @RequestParam(required = false) Long moradorId,
                                       @Valid @RequestBody CriarItemRequest request) {
        return ItemListaResponse.de(itemListaService.adicionar(casaId, moradorId, request));
    }

    /** ?pendentes=true (padrão) lista só o que falta comprar; false lista tudo. */
    @GetMapping
    public List<ItemListaResponse> listar(@PathVariable Long casaId,
                                          @RequestParam(defaultValue = "true") boolean pendentes) {
        var itens = pendentes
                ? itemListaService.listarPendentes(casaId)
                : itemListaService.listarTodos(casaId);
        return itens.stream().map(ItemListaResponse::de).toList();
    }

    @PatchMapping("/{itemId}/comprado")
    public ItemListaResponse marcarComprado(@PathVariable Long itemId,
                                            @RequestBody MarcarCompradoRequest request) {
        return ItemListaResponse.de(itemListaService.marcarComprado(itemId, request.comprado()));
    }

    @DeleteMapping("/{itemId}")
    public ResponseEntity<Void> remover(@PathVariable Long itemId) {
        itemListaService.remover(itemId);
        return ResponseEntity.noContent().build();
    }
}
