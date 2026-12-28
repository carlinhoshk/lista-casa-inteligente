package br.com.casalista.lista.repository;

import br.com.casalista.lista.model.CompraImportada;
import org.springframework.data.jpa.repository.JpaRepository;

/** Compras já importadas pela chave da NFC-e (anti-duplicidade da Foto 1). */
public interface CompraImportadaRepository extends JpaRepository<CompraImportada, Long> {

    boolean existsByCasaIdAndChave(Long casaId, String chave);
}
