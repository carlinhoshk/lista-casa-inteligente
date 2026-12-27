package br.com.casalista.lista.service;

import br.com.casalista.lista.dto.CriarCasaRequest;
import br.com.casalista.lista.exception.RecursoNaoEncontradoException;
import br.com.casalista.lista.model.Casa;
import br.com.casalista.lista.repository.CasaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Regras de negócio da casa: criação e busca (com 404 amigável).
 * Os demais serviços reusam {@link #buscarOuFalhar(Long)} em vez de repetir o tratamento.
 */
@Service
public class CasaService {

    private final CasaRepository casaRepository;

    public CasaService(CasaRepository casaRepository) {
        this.casaRepository = casaRepository;
    }

    @Transactional
    public Casa criar(CriarCasaRequest request) {
        Casa casa = new Casa();
        casa.setNome(request.nome());
        casa.setOrcamentoMensal(request.orcamentoMensal());
        return casaRepository.save(casa);
    }

    /** Busca a casa ou lança 404 — ponto único de erro para toda a API. */
    @Transactional(readOnly = true)
    public Casa buscarOuFalhar(Long casaId) {
        return casaRepository.findById(casaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Casa não encontrada: " + casaId));
    }
}
