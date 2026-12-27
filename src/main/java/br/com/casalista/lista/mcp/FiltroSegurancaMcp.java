package br.com.casalista.lista.mcp;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Segurança mínima do endpoint MCP (Sprint 5).
 *
 * <p>O starter MCP do Spring AI é conscientemente <b>sem autenticação</b>: qualquer
 * cliente que alcança {@code /mcp} pode listar e invocar todas as tools. Como nosso
 * servidor sobe numa VM pública (e o Muse Connector Platform exige um método de auth),
 * este filtro exige uma chave compartilhada (variável {@code MCP_API_KEY}) enviada como:</p>
 * <ul>
 *   <li>{@code Authorization: Bearer <chave>} (formato que connectors costumam usar), ou</li>
 *   <li>{@code X-API-Key: <chave>}.</li>
 * </ul>
 *
 * <p>Sem chave configurada, o endpoint responde <b>503</b> (falha fechada): é preferível
 * um MCP fora do ar a um MCP aberto por esquecimento. A REST não é afetada por este filtro.</p>
 */
@Component
public class FiltroSegurancaMcp extends OncePerRequestFilter {

    private static final String CAMINHO_MCP = "/mcp";

    private final String chaveEsperada;

    public FiltroSegurancaMcp(@Value("${app.mcp.api-key:}") String chaveEsperada) {
        this.chaveEsperada = chaveEsperada;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // O filtro só se aplica ao transporte MCP; a API REST continua sem este cadeado.
        return !request.getRequestURI().startsWith(CAMINHO_MCP);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain cadeia) throws ServletException, IOException {
        if (chaveEsperada == null || chaveEsperada.isBlank()) {
            responder(response, HttpStatus.SERVICE_UNAVAILABLE,
                    "MCP_API_KEY nao configurada no servidor; endpoint /mcp desabilitado.");
            return;
        }
        if (!chaveConfere(request)) {
            response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
            responder(response, HttpStatus.UNAUTHORIZED, "Chave de API invalida ou ausente.");
            return;
        }
        cadeia.doFilter(request, response);
    }

    /** Aceita Bearer ou X-API-Key, comparando em tempo constante (anti timing-attack). */
    private boolean chaveConfere(HttpServletRequest request) {
        String recebida = null;
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authorization != null && authorization.startsWith("Bearer ")) {
            recebida = authorization.substring("Bearer ".length()).trim();
        }
        if (recebida == null || recebida.isBlank()) {
            recebida = request.getHeader("X-API-Key");
        }
        if (recebida == null || recebida.isBlank()) {
            return false;
        }
        return MessageDigest.isEqual(
                chaveEsperada.getBytes(StandardCharsets.UTF_8),
                recebida.getBytes(StandardCharsets.UTF_8));
    }

    private void responder(HttpServletResponse response, HttpStatus status, String mensagem) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write("{\"erro\":\"" + mensagem + "\"}");
    }
}
