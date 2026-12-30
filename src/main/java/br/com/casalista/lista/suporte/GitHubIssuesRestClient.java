package br.com.casalista.lista.suporte;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Cria a issue pela API REST do GitHub ({@code POST /repos/{repo}/issues}).
 *
 * <p>O token vem do ambiente (SUPORTE_GITHUB_TOKEN) e deve ser um PAT fine-grained com
 * <b>só</b> "Issues: read and write" neste repositório. Ele nunca é logado nem devolvido
 * nas respostas; erros do GitHub viram uma mensagem genérica (502).</p>
 */
@Component
public class GitHubIssuesRestClient implements GitHubIssues {

    private static final Logger LOG = LoggerFactory.getLogger(GitHubIssuesRestClient.class);

    private final String repositorio;
    private final String token;
    private final RestClient cliente;

    public GitHubIssuesRestClient(@Value("${app.suporte.repo}") String repositorio,
                                  @Value("${app.suporte.github-token:}") String token,
                                  @Value("${app.suporte.api-url}") String apiUrl) {
        this.repositorio = repositorio;
        this.token = token;
        var fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout((int) Duration.ofSeconds(5).toMillis());
        fabrica.setReadTimeout((int) Duration.ofSeconds(10).toMillis());
        this.cliente = RestClient.builder().requestFactory(fabrica).baseUrl(apiUrl).build();
    }

    @Override
    @SuppressWarnings("unchecked")
    public IssueCriada criar(String titulo, String corpo, List<String> labels) {
        try {
            Map<String, Object> resposta = cliente.post()
                    // O repositório ("dono/nome") é concatenado: como variável de URI, a barra viraria %2F e o GitHub daria 404.
                    .uri("/repos/" + repositorio + "/issues")
                    .header("Authorization", "Bearer " + token)
                    .header("Accept", "application/vnd.github+json")
                    .header("X-GitHub-Api-Version", "2022-11-28")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("title", titulo, "body", corpo, "labels", labels))
                    .retrieve()
                    .body(Map.class);
            return new IssueCriada(((Number) resposta.get("number")).intValue(),
                    (String) resposta.get("html_url"));
        } catch (RestClientException | NullPointerException | ClassCastException e) {
            // Registra só o tipo e a mensagem do erro (nunca o token) para dar para diagnosticar na VM.
            LOG.warn("Falha ao criar issue de suporte no GitHub: {}", e.toString());
            throw new SuporteException(HttpStatus.BAD_GATEWAY,
                    "Nao consegui registrar o chamado no GitHub agora. Tente de novo mais tarde.");
        }
    }
}
