package br.com.casalista.lista.controller;

import br.com.casalista.lista.balcao.NotaFiscalRodapeService;
import br.com.casalista.lista.dto.ImportarNotaResponse;
import br.com.casalista.lista.dto.ImportarNotaUrlRequest;
import br.com.casalista.lista.dto.ValidarChaveRequest;
import br.com.casalista.lista.dto.ValidarChaveResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * Balcão — Nota pelo rodapé (Foto 1, sem OCR):
 * POST .../notas/validar-chave  → confere os 44 dígitos e devolve a URL oficial;
 * POST .../notas/importar-url   → importa os itens da consulta resumida (link do QR).
 */
@RestController
@RequestMapping("/api/casas/{casaId}/notas")
public class NotaFiscalController {

    private final NotaFiscalRodapeService notaService;

    public NotaFiscalController(NotaFiscalRodapeService notaService) {
        this.notaService = notaService;
    }

    @PostMapping("/validar-chave")
    public ValidarChaveResponse validarChave(@PathVariable Long casaId,
                                             @Valid @RequestBody ValidarChaveRequest request) {
        return notaService.validarChave(casaId, request.chave());
    }

    @PostMapping("/importar-url")
    public ImportarNotaResponse importar(@PathVariable Long casaId,
                                         @Valid @RequestBody ImportarNotaUrlRequest request) {
        return notaService.importarPorUrl(casaId, request.urlConsulta());
    }
}
