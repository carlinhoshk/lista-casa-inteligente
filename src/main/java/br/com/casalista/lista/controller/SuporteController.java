package br.com.casalista.lista.controller;

import br.com.casalista.lista.suporte.AbrirChamadoRequest;
import br.com.casalista.lista.suporte.ChamadoCriadoResponse;
import br.com.casalista.lista.suporte.SuporteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/**
 * Balcão — Suporte: {@code POST /api/casas/{casaId}/suporte} abre um chamado (issue do GitHub)
 * em nome de um morador. O Muse só deve chamar depois de mostrar o resumo e receber o "pode enviar".
 */
@RestController
@RequestMapping("/api/casas/{casaId}/suporte")
public class SuporteController {

    private final SuporteService suporteService;

    public SuporteController(SuporteService suporteService) {
        this.suporteService = suporteService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ChamadoCriadoResponse abrir(@PathVariable Long casaId,
                                       @Valid @RequestBody AbrirChamadoRequest request) {
        return suporteService.abrir(casaId, request);
    }
}
