package br.com.casalista.lista.suporte;

import java.util.List;

/** Porta para criar issues no GitHub; existe como interface para os testes não dependerem da rede. */
public interface GitHubIssues {

    IssueCriada criar(String titulo, String corpo, List<String> labels);

    record IssueCriada(int numero, String url) {
    }
}
