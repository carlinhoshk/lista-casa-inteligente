package br.com.casalista.lista.balcao;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Página pública de configuração para a família (Sprint 11) — é o destino do QR Code.
 *
 * <p>O QR impresso/compartilhado abre esta página no celular; a pessoa copia o prompt
 * e cola no Muse dela. A página <b>nunca</b> contém a chave da casa: a chave é digitada
 * só no formulário seguro do Muse, quando ele cria/atualiza o custom connector.</p>
 *
 * <p>Fica fora de `/api/**` de propósito: é uma página para humanos, sem dados da casa.
 * A base URL do prompt é montada do request (atrás do Funnel chegam proto/host públicos).</p>
 */
@RestController
public class PaginaSetupMuseController {

    @GetMapping(value = "/setup-muse", produces = MediaType.TEXT_HTML_VALUE)
    public String setup(HttpServletRequest request) {
        String base = basePublica(request);
        String prompt = promptConfiguracao(base);
        return """
                <!DOCTYPE html>
                <html lang="pt-BR">
                <head>
                  <meta charset="UTF-8">
                  <meta name="viewport" content="width=device-width, initial-scale=1">
                  <title>Lista Casa Inteligente — configurar seu Muse</title>
                  <style>
                    body { font-family: system-ui, sans-serif; margin: 1rem; line-height: 1.5; }
                    textarea { width: 100%; min-height: 340px; font-size: 0.95rem; }
                    button { font-size: 1.05rem; padding: 0.6rem 1rem; margin: 0.5rem 0; }
                    .aviso { background: #fff3cd; padding: 0.6rem 0.8rem; border-radius: 8px; }
                  </style>
                </head>
                <body>
                  <h1>Sua casa no Muse em 5 minutos</h1>
                  <ol>
                    <li>Copie o prompt abaixo.</li>
                    <li>Abra seu Muse e cole o prompt na conversa.</li>
                    <li>Quando ele pedir a <strong>chave da casa</strong>, digite-a
                        <strong>no formulário seguro</strong> (não cole a chave no chat e não use a chave do MCP).</li>
                    <li>Depois diga: <strong>“rotina da casa”</strong>.</li>
                  </ol>
                  <button onclick="document.getElementById('prompt').select();navigator.clipboard.writeText(document.getElementById('prompt').value);this.textContent='Copiado!'">
                    Copiar prompt
                  </button>
                  <textarea id="prompt" readonly>__PROMPT__</textarea>
                  <p class="aviso">Segurança: esta página é pública, mas <strong>não contém nenhuma chave</strong>.
                  A pessoa precisa da chave da casa (da família) para o Muse conseguir usar o servidor.</p>
                  <p>Especificação usada pelo Muse: <a href="__BASE__/v3/api-docs">/v3/api-docs</a></p>
                </body>
                </html>
                """.replace("__PROMPT__", prompt).replace("__BASE__", base);
    }

    /** O prompt único de configuração (mesma essência de docs/USUARIO-MUSE.md). */
    private String promptConfiguracao(String base) {
        return """
                A partir de agora, seja o assistente da nossa casa usando o connector
                "Lista Casa Inteligente" (o Balcão).
                - Se ele NÃO existir ainda, crie-o a partir da especificação
                  %s/v3/api-docs e me peça a chave da casa no formulário seguro.
                - Se ele JÁ existir (criado antes), atualize-o relendo essa mesma
                  especificação, para ganhar as rotas novas (rotina da semana,
                  descrição do produto e suporte).

                Guarde estas preferências:
                1. Toda vez que eu conversar com você, consulte primeiro a rotina da casa
                   e me pergunte SOMENTE os itens pendentes, um por vez, em linguagem simples.
                   Exemplo: "O café está cheio, pela metade ou quase acabando?"
                2. Para cada resposta minha, salve no servidor a última descrição do produto
                   (texto curto + status CHEIO / METADE / QUASE_ACABANDO / ACABOU / VENCENDO),
                   com meu nome de morador e a fonte (minha fala ou foto que eu mandei).
                3. Nunca apague nem zere estoque sem minha confirmação. Se eu disser "acabou",
                   pergunte se adiciono à lista de compras.
                4. Se eu mandar foto da geladeira ou do armário, compare com a despensa atual
                   e me mostre SÓ as diferenças para confirmar, antes de salvar.
                5. Se eu mandar foto da nota: não tente ler item por item da foto.
                   Peça/fotografe só o rodapé (QR + chave de 44 dígitos). Com o link
                   completo da consulta oficial, importe a nota pelo servidor.
                6. Se eu não souber meu moradorId, liste os moradores e pergunte quem sou eu.
                7. Fale em português, resposta curta, uma pergunta por vez.
                8. Se eu reclamar de algo (erro, item duplicado, algo confuso) ou sugerir uma
                   melhoria, ofereça abrir um chamado de suporte. Mostre o resumo curto, sem dados
                   privados, e SÓ envie (rota "suporte") depois que eu disser "pode enviar".
                   Depois me passe o número e o link do chamado.

                Depois de guardar isso, teste agora: consulte a rotina da casa e me mostre a fila da semana.
                """.formatted(base).strip();
    }

    /** Monta a base pública respeitando X-Forwarded-* do túnel/proxy. */
    private String basePublica(HttpServletRequest request) {
        String proto = primeiro(request.getHeader("X-Forwarded-Proto"), request.getScheme());
        String host = primeiro(request.getHeader("X-Forwarded-Host"), request.getHeader("Host"));
        if (host == null || host.isBlank()) {
            host = request.getServerName();
            int porta = request.getServerPort();
            boolean portaPadrao = ("http".equals(proto) && porta == 80) || ("https".equals(proto) && porta == 443);
            if (!portaPadrao && porta > 0) {
                host = host + ":" + porta;
            }
        }
        return proto + "://" + host;
    }

    private String primeiro(String... valores) {
        for (String valor : valores) {
            if (valor != null && !valor.isBlank()) {
                return valor.split(",")[0].trim();
            }
        }
        return null;
    }
}
