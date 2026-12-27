package br.com.casalista.lista.assistente;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

/**
 * Assistente com IA usando o Spring AI (somente no perfil {@code ai}).
 *
 * <p>Como funciona:</p>
 * <ol>
 *   <li>{@link ContextoAssistente} monta o contexto textual da casa (itens,
 *       total, orçamento e sugestões) — sem nenhum motivo privado;</li>
 *   <li>o {@code ChatClient} envia system prompt + contexto + pergunta do
 *       morador para o modelo configurado;</li>
 *   <li>o modelo responde em pt-BR, com base SOMENTE no contexto fornecido.</li>
 * </ol>
 *
 * <p>Qualquer falha da chamada (sem rede, sem chave, modelo indisponível) cai
 * para uma resposta de contingência com o contexto bruto — a aplicação nunca
 * quebra por causa da IA externa. Para ativar: empacote com {@code -Pai} e rode
 * com {@code SPRING_PROFILES_ACTIVE=ai} + {@code AI_API_KEY} (ver application-ai.yml).</p>
 */
@Service
@Profile("ai")
public class IaAssistenteCasa implements AssistenteCasa {

    /** Instrução de sistema: papel do assistente e regras de privacidade. */
    private static final String SYSTEM_PROMPT = """
            Você é o assistente pessoal da casa em uma lista de compras inteligente.
            Responda em português brasileiro, de forma curta e útil, usando SOMENTE o contexto fornecido.
            Se a informação não estiver no contexto, diga que não sabe.
            Nunca invente preços, itens ou restrições. Nunca mencione motivos privados de saúde dos moradores.
            """;

    private final ChatClient chatClient;
    private final ContextoAssistente contexto;

    public IaAssistenteCasa(ChatClient.Builder chatClientBuilder, ContextoAssistente contexto) {
        this.chatClient = chatClientBuilder
                .defaultSystem(SYSTEM_PROMPT)
                .build();
        this.contexto = contexto;
    }

    @Override
    public String modo() {
        return "ia";
    }

    @Override
    public String responder(Long casaId, String mensagem) {
        String contextoCasa = contexto.montar(casaId);
        try {
            String resposta = chatClient.prompt()
                    .user("Contexto da casa:\n" + contextoCasa + "\n\nPergunta do morador: " + mensagem)
                    .call()
                    .content();
            return resposta != null && !resposta.isBlank()
                    ? resposta
                    : "Não consegui formular uma resposta. Contexto atual:\n" + contextoCasa;
        } catch (Exception e) {
            // Contingência: a IA falhou, mas devolvemos os dados reais da casa.
            return "O modelo de IA não respondeu agora, mas aqui está o contexto atual da casa:\n" + contextoCasa;
        }
    }
}
