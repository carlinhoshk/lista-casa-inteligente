package br.com.casalista.lista.controller;

import br.com.casalista.lista.dto.GrupoCorredorResponse;
import br.com.casalista.lista.dto.ResumoListaResponse;
import br.com.casalista.lista.service.ResumoService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Inteligência básica da lista (Sprint 2):
 * GET .../resumo          -> total estimado x orçamento
 * GET .../itens/ordenados -> pendentes agrupados pela ordem dos corredores
 */
@RestController
@RequestMapping("/api/casas/{casaId}")
public class ResumoController {

    private final ResumoService resumoService;

    public ResumoController(ResumoService resumoService) {
        this.resumoService = resumoService;
    }

    @GetMapping("/resumo")
    public ResumoListaResponse resumo(@PathVariable Long casaId) {
        return resumoService.resumir(casaId);
    }

    @GetMapping("/itens/ordenados")
    public List<GrupoCorredorResponse> ordenados(@PathVariable Long casaId) {
        return resumoService.listarOrdenadoPorCorredor(casaId);
    }
}
