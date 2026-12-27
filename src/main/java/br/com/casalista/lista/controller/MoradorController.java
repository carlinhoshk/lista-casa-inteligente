package br.com.casalista.lista.controller;

import br.com.casalista.lista.dto.CriarMoradorRequest;
import br.com.casalista.lista.dto.MoradorResponse;
import br.com.casalista.lista.service.MoradorService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Moradores e restrições. A resposta expõe apenas os rótulos PÚBLICOS das
 * restrições (ex.: "sem glúten") — nunca o motivo privado (Sprint 2 estuda isso).
 */
@RestController
@RequestMapping("/api/casas/{casaId}/moradores")
public class MoradorController {

    private final MoradorService moradorService;

    public MoradorController(MoradorService moradorService) {
        this.moradorService = moradorService;
    }

    @PostMapping
    public MoradorResponse criar(@PathVariable Long casaId,
                                  @Valid @RequestBody CriarMoradorRequest request) {
        return MoradorResponse.de(moradorService.criar(casaId, request));
    }

    @GetMapping
    public List<MoradorResponse> listar(@PathVariable Long casaId) {
        return moradorService.listarPorCasa(casaId).stream().map(MoradorResponse::de).toList();
    }
}
