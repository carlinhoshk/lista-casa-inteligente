package br.com.casalista.lista.repository;

import br.com.casalista.lista.model.Morador;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Moradores de uma casa (usado também na negociação da Sprint 2). */
public interface MoradorRepository extends JpaRepository<Morador, Long> {

    List<Morador> findByCasaId(Long casaId);
}
