package br.com.casalista.lista.suporte;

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
                    .uri("/repos/{repo}/issues", repositorio)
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
            throw new SuporteException(HttpStatus.BAD_GATEWAY,
                    "Nao consegui registrar o chamado no GitHub agora. Tente de novo mais tarde.");
        }
    }
}
