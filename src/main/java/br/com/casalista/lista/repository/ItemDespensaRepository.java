package br.com.casalista.lista.repository;

import br.com.casalista.lista.model.ItemDespensa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Estoque atual da casa (despensa/geladeira). */
public interface ItemDespensaRepository extends JpaRepository<ItemDespensa, Long> {

    List<ItemDespensa> findByCasaIdOrderByNomeAsc(Long casaId);
}
