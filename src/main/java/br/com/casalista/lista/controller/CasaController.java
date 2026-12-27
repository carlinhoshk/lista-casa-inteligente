package br.com.casalista.lista.controller;

import br.com.casalista.lista.dto.CasaResponse;
import br.com.casalista.lista.dto.CriarCasaRequest;
import br.com.casalista.lista.service.CasaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * POST/GET /api/casas — criação e leitura da casa (unidade de compartilhamento).
 */
@RestController
@RequestMapping("/api/casas")
public class CasaController {

    private final CasaService casaService;

    public CasaController(CasaService casaService) {
        this.casaService = casaService;
    }

    @PostMapping
    public CasaResponse criar(@Valid @RequestBody CriarCasaRequest request) {
        return CasaResponse.de(casaService.criar(request));
    }

    @GetMapping("/{id}")
    public CasaResponse buscar(@PathVariable Long id) {
        return CasaResponse.de(casaService.buscarOuFalhar(id));
    }

    /** Atalho de estudo: cria a casa e já devolve o id para os curls seguintes. */
    @GetMapping
    public ResponseEntity<String> ajuda() {
        return ResponseEntity.ok("POST /api/casas {\"nome\":\"...\"} para criar; GET /api/casas/{id} para ler.");
    }
}
