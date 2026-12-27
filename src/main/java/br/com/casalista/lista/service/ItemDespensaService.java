package br.com.casalista.lista.service;

import br.com.casalista.lista.dto.CriarItemRequest;
import br.com.casalista.lista.exception.RecursoNaoEncontradoException;
import br.com.casalista.lista.model.CategoriaItem;
import br.com.casalista.lista.model.ItemDespensa;
import br.com.casalista.lista.repository.ItemDespensaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Despensa/estoque da casa. A Sprint 2 consulta esta despensa para sugerir
 * reposição automática quando a quantidade fica abaixo do mínimo configurado.
 */
@Service
public class ItemDespensaService {

    private final ItemDespensaRepository itemDespensaRepository;
    private final CasaService casaService;

    public ItemDespensaService(ItemDespensaRepository itemDespensaRepository, CasaService casaService) {
        this.itemDespensaRepository = itemDespensaRepository;
        this.casaService = casaService;
    }

    @Transactional
    public ItemDespensa adicionar(Long casaId, CriarItemRequest request) {
        ItemDespensa item = new ItemDespensa();
        item.setNome(request.nome().trim());
        item.setQuantidade(request.quantidade() != null ? request.quantidade() : BigDecimal.ONE);
        item.setUnidade(request.unidade());
        item.setCategoria(request.categoria() != null ? request.categoria() : CategoriaItem.OUTROS);
        item.setQuantidadeMinima(request.quantidadeMinima());
        item.setCasa(casaService.buscarOuFalhar(casaId));
        return itemDespensaRepository.save(item);
    }

    @Transactional(readOnly = true)
    public List<ItemDespensa> listar(Long casaId) {
        casaService.buscarOuFalhar(casaId);
        return itemDespensaRepository.findByCasaIdOrderByNomeAsc(casaId);
    }

    /** Atualiza a quantidade em estoque (ex.: "acabou o arroz" → quantidade 0). */
    @Transactional
    public ItemDespensa atualizarQuantidade(Long itemId, BigDecimal novaQuantidade) {
        ItemDespensa item = itemDespensaRepository.findById(itemId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Item da despensa não encontrado: " + itemId));
        item.setQuantidade(novaQuantidade);
        return item;
    }
}
