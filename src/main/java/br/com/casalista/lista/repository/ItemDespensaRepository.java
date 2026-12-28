package br.com.casalista.lista.repository;

import br.com.casalista.lista.model.ItemDespensa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/** Estoque atual da casa (despensa/geladeira). */
public interface ItemDespensaRepository extends JpaRepository<ItemDespensa, Long> {

    List<ItemDespensa> findByCasaIdOrderByNomeAsc(Long casaId);

    /** Casa o produto da nota pelo código da loja (importação da Foto 1). */
    Optional<ItemDespensa> findByCasaIdAndCodigoExterno(Long casaId, String codigoExterno);

    /** Casa pelo nome quando a nota não traz código utilizável. */
    List<ItemDespensa> findByCasaIdAndNomeIgnoreCase(Long casaId, String nome);
}
