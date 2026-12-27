package br.com.casalista.lista.service;

import br.com.casalista.lista.dto.CriarMoradorRequest;
import br.com.casalista.lista.model.Morador;
import br.com.casalista.lista.model.Restricao;
import br.com.casalista.lista.repository.MoradorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Cadastro de moradores e suas restrições.
 * O motivo privado é persistido aqui (contexto local do morador) e nunca projetado nas DTOs.
 */
@Service
public class MoradorService {

    private final MoradorRepository moradorRepository;
    private final CasaService casaService;

    public MoradorService(MoradorRepository moradorRepository, CasaService casaService) {
        this.moradorRepository = moradorRepository;
        this.casaService = casaService;
    }

    @Transactional
    public Morador criar(Long casaId, CriarMoradorRequest request) {
        Morador morador = new Morador();
        morador.setNome(request.nome());
        morador.setCasa(casaService.buscarOuFalhar(casaId));

        // Restrições declaradas: tipo público + motivo privado (fica só no banco).
        if (request.restricoes() != null) {
            request.restricoes().stream()
                    .filter(r -> r.tipo() != null)
                    .forEach(r -> {
                        Restricao restricao = new Restricao();
                        restricao.setTipo(r.tipo());
                        restricao.setMotivoPrivado(r.motivoPrivado());
                        restricao.setMorador(morador);
                        morador.getRestricoes().add(restricao);
                    });
        }
        return moradorRepository.save(morador);
    }

    @Transactional(readOnly = true)
    public List<Morador> listarPorCasa(Long casaId) {
        casaService.buscarOuFalhar(casaId); // garante 404 se a casa não existir
        return moradorRepository.findByCasaId(casaId);
    }
}
