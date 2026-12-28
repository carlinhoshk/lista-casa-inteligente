package br.com.casalista.lista.service;

import br.com.casalista.lista.dto.AtualizarDescricaoProdutoRequest;
import br.com.casalista.lista.dto.CriarItemRequest;
import br.com.casalista.lista.exception.RecursoNaoEncontradoException;
import br.com.casalista.lista.model.CategoriaItem;
import br.com.casalista.lista.model.FonteDescricao;
import br.com.casalista.lista.model.ItemDespensa;
import br.com.casalista.lista.repository.ItemDespensaRepository;
import br.com.casalista.lista.repository.MoradorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Despensa/estoque da casa. A Sprint 2 consulta esta despensa para sugerir
 * reposição automática quando a quantidade fica abaixo do mínimo configurado.
 */
@Service
public class ItemDespensaService {

    private final ItemDespensaRepository itemDespensaRepository;
    private final CasaService casaService;
    private final MoradorRepository moradorRepository;

    public ItemDespensaService(ItemDespensaRepository itemDespensaRepository, CasaService casaService,
                               MoradorRepository moradorRepository) {
        this.itemDespensaRepository = itemDespensaRepository;
        this.casaService = casaService;
        this.moradorRepository = moradorRepository;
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
        var itens = itemDespensaRepository.findByCasaIdOrderByNomeAsc(casaId);
        // Inicializa o autor da descrição dentro da sessão: a DTO é montada fora da
        // transação e, com open-in-view=false, um proxy preguiçoso lançaria exceção.
        itens.forEach(this::inicializarAutorDescricao);
        return itens;
    }

    /** Atualiza a quantidade em estoque (ex.: "acabou o arroz" → quantidade 0). */
    @Transactional
    public ItemDespensa atualizarQuantidade(Long itemId, BigDecimal novaQuantidade) {
        ItemDespensa item = buscarOuFalhar(itemId);
        item.setQuantidade(novaQuantidade);
        inicializarAutorDescricao(item);
        return item;
    }

    /**
     * Registra a "Última Descrição do Produto" (Sprint 9): texto livre + status +
     * proveniência, em nome de um morador — é assim que o Muse de qualquer um dos
     * 3 atualiza a ficha que os outros Muses vão ler. Campos opcionais só mudam se vierem.
     */
    @Transactional
    public ItemDespensa atualizarDescricao(Long casaId, Long itemId, AtualizarDescricaoProdutoRequest request) {
        ItemDespensa item = buscarOuFalhar(itemId);
        if (!item.getCasa().getId().equals(casaId)) {
            throw new RecursoNaoEncontradoException("Item da despensa não encontrado nesta casa: " + itemId);
        }
        if (request.moradorId() != null) {
            item.setDescricaoPor(moradorRepository.findById(request.moradorId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Morador não encontrado: " + request.moradorId())));
        }
        item.setUltimaDescricao(request.texto().trim());
        if (request.status() != null) {
            item.setStatusProduto(request.status());
        }
        item.setDescricaoFonte(request.fonte() != null ? request.fonte() : FonteDescricao.FALA_USUARIO);
        item.setDescricaoAtualizadaEm(LocalDateTime.now());
        if (request.quantidadeAtual() != null) {
            item.setQuantidade(request.quantidadeAtual());
        }
        if (request.consumoDiarioEstimado() != null) {
            item.setConsumoDiarioEstimado(request.consumoDiarioEstimado());
        }
        if (request.validade() != null) {
            item.setValidade(request.validade());
        }
        inicializarAutorDescricao(item);
        return item;
    }

    public ItemDespensa buscarOuFalhar(Long itemId) {
        return itemDespensaRepository.findById(itemId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Item da despensa não encontrado: " + itemId));
    }

    private void inicializarAutorDescricao(ItemDespensa item) {
        if (item.getDescricaoPor() != null) {
            item.getDescricaoPor().getNome();
        }
    }
}
