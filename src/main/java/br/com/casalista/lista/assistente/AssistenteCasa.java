package br.com.casalista.lista.assistente;

/**
 * Contrato do assistente da casa (Sprint 3).
 *
 * <p>Duas implementações, escolhidas por perfil do Spring:</p>
 * <ul>
 *   <li>{@code RegrasAssistenteCasa} (perfil padrão, {@code !ai}): responde com
 *       regras locais, sem chamar IA externa — ideal para a VM Oracle de 2 GB
 *       e para desenvolvimento/testes sem chave de API;</li>
 *   <li>{@code IaAssistenteCasa} (perfil {@code ai}): usa o {@code ChatClient}
 *       do Spring AI com um modelo OpenAI-compatible.</li>
 * </ul>
 *
 * <p>As duas implementações recebem o MESMO contexto (resumo + itens + sugestões)
 * montado por {@code ContextoAssistente}, então trocar de modo não muda o comportamento
 * visível além da qualidade das respostas em linguagem natural.</p>
 */
public interface AssistenteCasa {

    /** Responde a uma pergunta/comando sobre a casa em linguagem natural (pt-BR). */
    String responder(Long casaId, String mensagem);

    /** Identificador do modo atual ("regras" ou "ia"), exposto na resposta da API. */
    String modo();
}
