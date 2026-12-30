package br.com.casalista.lista.suporte;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Fala com um servidor HTTP falso (nenhuma rede real) para garantir o contrato com a API do
 * GitHub: caminho exato {@code /repos/dono/nome/issues} (sem %2F), token no cabeçalho e
 * leitura de número/URL da resposta. Pega o bug de a barra do repositório ser codificada.
 */
class GitHubIssuesRestClientTest {

    private HttpServer servidor;
    private final AtomicReference<String> caminho = new AtomicReference<>();
    private final AtomicReference<String> autorizacao = new AtomicReference<>();
    private final AtomicReference<String> corpoRecebido = new AtomicReference<>();
    private volatile int statusResposta = 201;

    @BeforeEach
    void sobe() throws Exception {
        servidor = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        servidor.createContext("/", troca -> {
            caminho.set(troca.getRequestURI().getRawPath());
            autorizacao.set(troca.getRequestHeaders().getFirst("Authorization"));
            corpoRecebido.set(new String(troca.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            byte[] resposta = statusResposta == 201
                    ? "{\"number\":9,\"html_url\":\"https://github.com/dono/nome/issues/9\"}".getBytes(StandardCharsets.UTF_8)
                    : "{\"message\":\"Not Found\"}".getBytes(StandardCharsets.UTF_8);
            troca.getResponseHeaders().add("Content-Type", "application/json");
            troca.sendResponseHeaders(statusResposta, resposta.length);
            troca.getResponseBody().write(resposta);
            troca.close();
        });
        servidor.start();
    }

    @AfterEach
    void desliga() {
        servidor.stop(0);
    }

    private GitHubIssuesRestClient cliente() {
        return new GitHubIssuesRestClient("dono/nome", "token-de-teste",
                "http://127.0.0.1:" + servidor.getAddress().getPort());
    }

    @Test
    void usaCaminhoLiteralEEnviaToken() {
        var issue = cliente().criar("[Muse] oi", "corpo", List.of("suporte", "origem:muse"));

        assertThat(caminho.get()).isEqualTo("/repos/dono/nome/issues");
        assertThat(autorizacao.get()).isEqualTo("Bearer token-de-teste");
        assertThat(corpoRecebido.get()).contains("\"origem:muse\"");
        assertThat(issue.numero()).isEqualTo(9);
        assertThat(issue.url()).endsWith("/issues/9");
    }

    @Test
    void erroDoGitHubViraBadGatewaySemVazarDetalhes() {
        statusResposta = 404;

        assertThatThrownBy(() -> cliente().criar("t", "c", List.of("suporte")))
                .isInstanceOf(SuporteException.class)
                .hasMessageNotContaining("token-de-teste");
    }
}
