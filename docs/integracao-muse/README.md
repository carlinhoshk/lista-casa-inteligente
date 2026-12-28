# Integração Muse × ListaCasa — índice

Esta pasta separa **o que o nosso servidor faz**, **o que o Muse faz** e
**como melhorar a conversa entre os dois** — sem confundir os canais:

- 🛒 **Balcão da Casa (REST)** — o que os Muses da família usam hoje via custom connector.
- 🔔 **Sino do Portal (MCP)** — o mesmo backend exposto para o portal oficial e clientes MCP.

## Arquivos

1. [`01-o-que-o-servidor-faz-e-nao-faz.md`](01-o-que-o-servidor-faz-e-nao-faz.md) — capacidades atuais, limites da VM e o que **não** existe (push, OCR, previsão automática).
2. [`02-memoria-muse-vs-backend.md`](02-memoria-muse-vs-backend.md) — quem lembra o quê, e o desenho da **“Última Descrição do Produto”** compartilhada.
3. [`03-rotina-semanal-e-lembretes.md`](03-rotina-semanal-e-lembretes.md) — por que o servidor não “acorda” o Muse — e por que lembrete aqui é **fila de pendências**, não alarme.
4. [`04-melhorando-a-integracao-muse.md`](04-melhorando-a-integracao-muse.md) — roadmap: endpoint de contexto/rotina, status estruturado, prompts para os 3 Muses e paridade MCP.

Para o uso do dia a dia (sem detalhes técnicos), comece pelo guia
[`../USUARIO-MUSE.md`](../USUARIO-MUSE.md) — um prompt só para configurar tudo.

## Tese em uma frase

> O servidor é a **memória compartilhada e confiável** da casa; o Muse é a
> **voz e a iniciativa** — ele pergunta, interpreta e escreve no servidor
> quando a conversa acontece. Nenhum dos dois faz o papel do outro.
