package br.com.casalista.lista.balcao;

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
import java.util.Arrays;

/**
 * Cadeado do <b>Balcão da Casa</b> (a API REST): exige a chave da casa nas rotas /api/**.
 *
 * <p>Conceito da Sprint 7 para não confundir os canais:</p>
 * <ul>
 *   <li><b>Balcão da Casa</b> = REST (`controller/` + este pacote `balcao/`): é onde os
 *       Muses da família fazem pedidos via <i>custom connector</i> em cada conta;</li>
 *   <li><b>Sino do Portal</b> = MCP (pacote `mcp/`): campainha de tools para o portal
 *       oficial de connectors e para clientes MCP de desenvolvimento.</li>
 * </ul>
 *
 * <p>Regras:</p>
 * <ul>
 *   <li>Chave em {@code X-API-Key} ou {@code Authorization: Bearer} (a mesma que cada
 *       morador cadastra no cofre do seu Muse ao criar o custom connector);</li>
 *   <li>{@code GET /api/saude} é público (prova de vida); OpenAPI (`/v3/api-docs`,
 *       Swagger UI) também não passa por aqui — a especificação não tem dados;</li>
 *   <li>Em <b>prod sem chave configurada → 503</b> (falha fechada); fora de prod e sem
 *       chave, libera (desenvolvimento local/testes sem segredo). O MCP tem seu próprio
 *       cadeado em {@code FiltroSegurancaMcp} — são chaves diferentes de propósito.</li>
 * </ul>
 */
@Component
public class CadeadoBalcaoFiltro extends OncePerRequestFilter {

    private static final String PREFIXO_API = "/api/";
    private static final String SAUDE = "/api/saude";

    private final String chaveEsperada;
    private final String perfisAtivos;

    public CadeadoBalcaoFiltro(@Value("${app.rest.api-key:}") String chaveEsperada,
                               @Value("${spring.profiles.active:}") String perfisAtivos) {
        this.chaveEsperada = chaveEsperada;
        this.perfisAtivos = perfisAtivos;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String uri = request.getRequestURI();
        // Só cadeia o Balcão; /mcp (Sino), OpenAPI, desafio do portal e estáticos passam livres.
        return !uri.startsWith(PREFIXO_API) || SAUDE.equals(uri);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain cadeia) throws ServletException, IOException {
        if (chaveEsperada == null || chaveEsperada.isBlank()) {
            if (perfilProdAtivo()) {
                responder(response, HttpStatus.SERVICE_UNAVAILABLE,
                        "CASA_API_KEY nao configurada; Balcao REST desabilitado em producao.");
                return;
            }
            cadeia.doFilter(request, response); // dev local sem segredo: não atrapalha os testes
            return;
        }
        if (!chaveConfere(request)) {
            response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
            responder(response, HttpStatus.UNAUTHORIZED, "Chave da casa invalida ou ausente.");
            return;
        }
        cadeia.doFilter(request, response);
    }

    /** Aceita X-API-Key ou Bearer, comparando em tempo constante. */
    private boolean chaveConfere(HttpServletRequest request) {
        String recebida = request.getHeader("X-API-Key");
        if (recebida == null || recebida.isBlank()) {
            String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
            if (authorization != null && authorization.startsWith("Bearer ")) {
                recebida = authorization.substring("Bearer ".length()).trim();
            }
        }
        if (recebida == null || recebida.isBlank()) {
            return false;
        }
        return MessageDigest.isEqual(
                chaveEsperada.getBytes(StandardCharsets.UTF_8),
                recebida.getBytes(StandardCharsets.UTF_8));
    }

    private boolean perfilProdAtivo() {
        if (perfisAtivos == null || perfisAtivos.isBlank()) {
            return false;
        }
        return Arrays.stream(perfisAtivos.split(","))
                .map(String::trim)
                .anyMatch("prod"::equalsIgnoreCase);
    }

    private void responder(HttpServletResponse response, HttpStatus status, String mensagem) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write("{\"erro\":\"" + mensagem + "\"}");
    }
}
