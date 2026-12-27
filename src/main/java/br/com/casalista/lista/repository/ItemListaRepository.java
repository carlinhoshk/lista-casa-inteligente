package br.com.casalista.lista.repository;

import br.com.casalista.lista.model.ItemLista;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Itens da lista de compras de cada casa. */
public interface ItemListaRepository extends JpaRepository<ItemLista, Long> {

    /** Todos os itens da casa (comprados e pendentes), na ordem de cadastro. */
    List<ItemLista> findByCasaIdOrderByIdAsc(Long casaId);

    /** Apenas os pendentes — é a lista que interessa na estimativa e na negociação. */
    List<ItemLista> findByCasaIdAndCompradoFalseOrderByIdAsc(Long casaId);

    /** Evita sugerir reposição de algo que já está na lista. */
    boolean existsByCasaIdAndNomeIgnoreCase(Long casaId, String nome);
}
