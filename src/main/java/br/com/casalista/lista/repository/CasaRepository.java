package br.com.casalista.lista.repository;

import br.com.casalista.lista.model.Casa;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repositório da casa. As consultas por casa_id ficam nos repositórios dos itens/moradores. */
public interface CasaRepository extends JpaRepository<Casa, Long> {
}
