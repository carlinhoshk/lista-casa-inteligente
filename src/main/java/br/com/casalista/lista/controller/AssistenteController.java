package br.com.casalista.lista.controller;

import br.com.casalista.lista.assistente.AssistenteCasa;
import br.com.casalista.lista.dto.PerguntaAssistenteRequest;
import br.com.casalista.lista.dto.RespostaAssistenteResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * POST /api/casas/{casaId}/assistente/perguntar
 *
 * <p>Endpoint único do "chat" com o assistente da casa. No perfil padrão, quem
 * responde é o assistente por regras; com {@code SPRING_PROFILES_ACTIVE=ai},
 * quem responde é o modelo via Spring AI (ChatClient). O campo
 * {@code modoAssistente} da resposta deixa claro qual foi usado.</p>
 */
@RestController
@RequestMapping("/api/casas/{casaId}/assistente")
public class AssistenteController {

    private final AssistenteCasa assistenteCasa;

    public AssistenteController(AssistenteCasa assistenteCasa) {
        this.assistenteCasa = assistenteCasa;
    }

    @PostMapping("/perguntar")
    public RespostaAssistenteResponse perguntar(@PathVariable Long casaId,
                                                @Valid @RequestBody PerguntaAssistenteRequest request) {
        return new RespostaAssistenteResponse(
                assistenteCasa.responder(casaId, request.mensagem()),
                assistenteCasa.modo());
    }
}
