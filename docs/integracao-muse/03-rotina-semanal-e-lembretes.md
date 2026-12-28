# 03 — Rotina semanal e o sentido dos lembretes

## A dúvida central, respondida

> Nosso servidor consegue “acordar”/pingar o Muse de um usuário e perguntar algo?

**Não.** O Muse de consumo é uma conversa iniciada pelo usuário; nosso servidor,
sozinho, não tem canal para abrir conversa nele. (No MCP há notificações de
protocolo, mas só com um cliente conectado na sessão — também não acorda ninguém.)

## Então para que serve “lembrete” no servidor?

Lembrete aqui **não é alarme**: é uma **fila de pendências calculada na leitura**.
O servidor não chama ninguém; ele apenas responde “o que merece atenção agora”
de forma ordenada, para o Muse agir quando a conversa acontecer:

```text
GET /api/casas/1/rotina-semana   (proposto)
→ itens vencendo, com estoque mínimo estourado, sem descrição há +7 dias,
  sem baixa registrada há +14 dias, com previsão de acabar em ≤3 dias
→ ordenados por prioridade, com a última descrição de cada um
```

Sentidos reais dessa fila:

1. **O Muse não precisa decorar nada** — ele busca a fila e pergunta só o necessário.
2. **Um morador adianta o outro**: se a Maria respondeu ontem, o item sai da fila.
3. **Funciona sem servidor “esperto”**: cálculo sob demanda, zero cron, ideal para a VM de 1 GB.
4. Se um dia houver canal externo (WhatsApp/e-mail), a mesma fila vira o conteúdo da mensagem.

## A personalidade semanal (onde ela mora)

A iniciativa é do Muse, disparada pela rotina dele — não pela VM. O desenho que funciona:

1. O morador pede/lembra o Muse de revisar a casa (ou o padrão semanal está na memória da conta dele).
2. O Muse chama a rotina e recebe a fila já priorizada.
3. **Uma pergunta por vez**, em linguagem de casa — pensada também para idoso:
   “O café está cheio, pela metade ou quase acabando?”
4. A resposta vira descrição/status no backend (`FALA_USUARIO`), com autor e data.
5. Se a resposta for “acabou”, o Muse propõe adicionar à lista — confirmando antes.

Exemplo de instrução para cada Muse (uma vez, na conta de cada morador):

> “Toda semana, quando eu falar com você, consulte a rotina da casa no nosso
> servidor e me pergunte os itens pendentes, um por um, em linguagem simples.
> Poupe o que já foi atualizado nos últimos 2 dias. Nunca apague estoque sem minha confirmação.”

## Resumo honesto

Sem canal de push, “lembrete do servidor” = **estado pronto para o Muse puxar**.
Se um dia quiser aviso sem abrir o Muse, o caminho é outro (mensagem para a pessoa),
nunca fingir que o servidor conversa sozinho com o agente.
