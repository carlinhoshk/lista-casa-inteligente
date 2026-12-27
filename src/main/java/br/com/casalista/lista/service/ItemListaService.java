package br.com.casalista.lista.service;

import br.com.casalista.lista.dto.CriarItemRequest;
import br.com.casalista.lista.exception.RecursoNaoEncontradoException;
import br.com.casalista.lista.model.CategoriaItem;
import br.com.casalista.lista.model.ItemLista;
import br.com.casalista.lista.repository.ItemListaRepository;
import br.com.casalista.lista.repository.MoradorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Lista de compras da casa: adicionar (com autor), listar, marcar comprado e remover.
 * A Sprint 2 reutiliza estes métodos como "ferramentas" do assistente.
 */
@Service
public class ItemListaService {

    private final ItemListaRepository itemListaRepository;
    private final MoradorRepository moradorRepository;
    private final CasaService casaService;

    public ItemListaService(ItemListaRepository itemListaRepository,
                             MoradorRepository moradorRepository,
                             CasaService casaService) {
        this.itemListaRepository = itemListaRepository;
        this.moradorRepository = moradorRepository;
        this.casaService = casaService;
    }

    @Transactional
    public ItemLista adicionar(Long casaId, Long moradorId, CriarItemRequest request) {
        ItemLista item = new ItemLista();
        item.setNome(request.nome().trim());
        item.setQuantidade(request.quantidade() != null ? request.quantidade() : BigDecimal.ONE);
        item.setUnidade(request.unidade());
        item.setCategoria(request.categoria() != null ? request.categoria() : CategoriaItem.OUTROS);
        item.setPrecoEstimado(request.precoEstimado());
        item.setCasa(casaService.buscarOuFalhar(casaId));
        if (moradorId != null) {
            item.setAdicionadoPor(moradorRepository.findById(moradorId)
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Morador não encontrado: " + moradorId)));
        }
        return itemListaRepository.save(item);
    }

    /** Itens pendentes (não comprados), ordem de cadastro — base da estimativa e da negociação. */
    @Transactional(readOnly = true)
    public List<ItemLista> listarPendentes(Long casaId) {
        casaService.buscarOuFalhar(casaId);
        var itens = itemListaRepository.findByCasaIdAndCompradoFalseOrderByIdAsc(casaId);
        // Forçamos a inicialização do autor DENTRO da sessão/transação: com
        // open-in-view=false, acessar adicionadoPor depois (na DTO) lançaria
        // LazyInitializationException. É a forma correta de lidar com isso.
        itens.forEach(i -> {
            if (i.getAdicionadoPor() != null) {
                i.getAdicionadoPor().getNome();
            }
        });
        return itens;
    }

    /** Todos os itens da casa, comprados ou não. */
    @Transactional(readOnly = true)
    public List<ItemLista> listarTodos(Long casaId) {
        casaService.buscarOuFalhar(casaId);
        var itens = itemListaRepository.findByCasaIdOrderByIdAsc(casaId);
        // Mesmo cuidado com o autor preguiçoso (ver listarPendentes).
        itens.forEach(i -> {
            if (i.getAdicionadoPor() != null) {
                i.getAdicionadoPor().getNome();
            }
        });
        return itens;
    }

    /** Marca/desmarca um item como comprado (usado no mercado, com o celular na mão). */
    @Transactional
    public ItemLista marcarComprado(Long itemId, boolean comprado) {
        ItemLista item = buscarOuFalhar(itemId);
        item.setComprado(comprado);
        inicializarAutor(item); // mesmo cuidado das listagens (DTO fora da sessão)
        return item;
    }

    /**
     * Inicializa o autor preguiçoso dentro da sessão atual.
     * Com open-in-view=false, qualquer acesso depois da transação fechar
     * lançaria LazyInitializationException na hora de montar a DTO.
     */
    private void inicializarAutor(ItemLista item) {
        if (item.getAdicionadoPor() != null) {
            item.getAdicionadoPor().getNome();
        }
    }

    @Transactional
    public void remover(Long itemId) {
        ItemLista item = buscarOuFalhar(itemId);
        itemListaRepository.delete(item);
    }

    public ItemLista buscarOuFalhar(Long itemId) {
        return itemListaRepository.findById(itemId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Item não encontrado: " + itemId));
    }
}
