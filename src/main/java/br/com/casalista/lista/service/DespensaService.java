package br.com.casalista.lista.service;

import br.com.casalista.lista.dto.CriarItemRequest;
import br.com.casalista.lista.dto.ItemListaResponse;
import br.com.casalista.lista.dto.SugestaoReposicaoResponse;
import br.com.casalista.lista.model.ItemDespensa;
import br.com.casalista.lista.repository.ItemDespensaRepository;
import br.com.casalista.lista.repository.ItemListaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Sugestão de reposição a partir da despensa (Sprint 2).
 *
 * <p>Regra: item da despensa com {@code quantidade < quantidadeMinima} e que
 * ainda não está na lista de compras vira sugestão. O morador confirma com
 * {@link #adicionarSugestao(Long, Long)} — ou seja, a automação PROPÕE, o
 * humano decide (mesmo espírito dos HITL checks do Muse).</p>
 */
@Service
public class DespensaService {

    private final ItemDespensaRepository itemDespensaRepository;
    private final ItemListaRepository itemListaRepository;
    private final ItemListaService itemListaService;
    private final CasaService casaService;

    public DespensaService(ItemDespensaRepository itemDespensaRepository,
                           ItemListaRepository itemListaRepository,
                           ItemListaService itemListaService,
                           CasaService casaService) {
        this.itemDespensaRepository = itemDespensaRepository;
        this.itemListaRepository = itemListaRepository;
        this.itemListaService = itemListaService;
        this.casaService = casaService;
    }

    /** Itens da despensa abaixo do mínimo e fora da lista atual. */
    @Transactional(readOnly = true)
    public List<SugestaoReposicaoResponse> sugerirReposicao(Long casaId) {
        casaService.buscarOuFalhar(casaId);
        return itemDespensaRepository.findByCasaIdOrderByNomeAsc(casaId).stream()
                .filter(this::precisaRepor)
                .filter(item -> !itemListaRepository.existsByCasaIdAndNomeIgnoreCase(casaId, item.getNome()))
                .map(item -> new SugestaoReposicaoResponse(
                        item.getId(), item.getNome(), item.getCategoria().name(),
                        item.getQuantidade(), item.getQuantidadeMinima(),
                        item.getQuantidadeMinima(), // sugestão: repor até o mínimo
                        item.getUnidade()))
                .toList();
    }

    /**
     * Aceita a sugestão: adiciona o item à lista de compras com a quantidade
     * mínima da despensa. Retorna o item criado na lista.
     */
    @Transactional
    public ItemListaResponse adicionarSugestao(Long casaId, Long itemDespensaId) {
        ItemDespensa item = itemDespensaRepository.findById(itemDespensaId)
                .orElseThrow(() -> new IllegalArgumentException("Item da despensa não encontrado: " + itemDespensaId));

        var request = new CriarItemRequest(
                item.getNome(),
                item.getQuantidadeMinima() != null ? item.getQuantidadeMinima() : BigDecimal.ONE,
                item.getUnidade(),
                item.getCategoria(),
                null, null);
        return ItemListaResponse.de(itemListaService.adicionar(casaId, null, request));
    }

    /** true quando há mínimo configurado e o estoque está abaixo dele (quantidade nula conta como 0). */
    private boolean precisaRepor(ItemDespensa item) {
        if (item.getQuantidadeMinima() == null) {
            return false;
        }
        BigDecimal atual = item.getQuantidade() != null ? item.getQuantidade() : BigDecimal.ZERO;
        return atual.compareTo(item.getQuantidadeMinima()) < 0;
    }
}
