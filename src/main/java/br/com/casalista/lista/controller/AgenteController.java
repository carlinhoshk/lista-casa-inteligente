package br.com.casalista.lista.controller;

import br.com.casalista.lista.dto.ProporItemRequest;
import br.com.casalista.lista.dto.ResultadoNegociacaoResponse;
import br.com.casalista.lista.service.AgenteNegociacaoService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * Simulação da negociação agente-a-agente da Muse Network (Sprint 2):
 * POST /api/casas/{casaId}/agentes/propor
 * O "agente" do morador propõe um item; os agentes dos outros moradores
 * barram itens incompatíveis com as restrições deles (sem revelar motivos).
 */
@RestController
@RequestMapping("/api/casas/{casaId}/agentes")
public class AgenteController {

    private final AgenteNegociacaoService agenteNegociacaoService;

    public AgenteController(AgenteNegociacaoService agenteNegociacaoService) {
        this.agenteNegociacaoService = agenteNegociacaoService;
    }

    @PostMapping("/propor")
    public ResultadoNegociacaoResponse propor(@PathVariable Long casaId,
                                              @Valid @RequestBody ProporItemRequest request) {
        return agenteNegociacaoService.proporItem(casaId, request);
    }
}
