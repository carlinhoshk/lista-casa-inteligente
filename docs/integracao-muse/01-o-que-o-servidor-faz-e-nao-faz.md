# 01 — O que o servidor faz (e o que não faz)

## Hoje, em produção na VM

| Capacidade | Balcão (REST) | Sino (MCP) |
|---|---|---|
| Casa, moradores e restrições (rótulo público) | ✅ `/api/casas/**` | ✅ tools de casa/morador |
| Lista de compras (adicionar, listar, ordenar por corredor, marcar comprado) | ✅ | ✅ (13 tools) |
| Despensa (criar, listar, ajustar quantidade) | ✅ | ✅ |
| Resumo/orçamento e sugestão de reposição por mínimo | ✅ | ✅ |
| Negociação entre “agentes” (`propor` respeitando restrições) | ✅ | ✅ |
| Nota pelo rodapé: validar chave e importar pela URL do QR | ✅ | ❌ (ainda não espelhado) |
| Assistente da casa (regras local ou IA via perfil `ai`) | ✅ endpoint próprio | ❌ |
| Último preço + código da loja por item | ✅ (desde a Sprint 8) | parcial (no texto da tool) |
| OpenAPI para criar custom connectors | ✅ `/v3/api-docs` | — |

Guardrails atuais: REST em produção exige `CASA_API_KEY`; MCP exige `MCP_API_KEY`;
a chave da NFC-e importada uma vez não entra de novo (409).

## O que o servidor **não** faz (e não adianta fingir)

- **Não acorda nem faz push para o Muse** de ninguém. Servidor HTTP só responde
  requisição — quem inicia a conversa é sempre o usuário (ou um cliente MCP conectado).
- **Não lê foto.** OCR/visão moram no Muse. O backend recebe JSON já extraído.
  A exceção desenhada é a nota: em vez de OCR, importa a consulta oficial pelo link do QR.
- **Não tem relógio de consumo.** Sem registro de baixas/ajustes, não há como
  “prever” quanto falta — só estimar se alguém informar o ritmo.
- **Não notifica pessoas** (WhatsApp/e-mail/push) — nenhum canal externo está ligado.
- **Não roda modelo pesado local.** A VM tem ~1 GB útil; IA generativa, quando usada,
  é externa via perfil `ai` (e, no uso normal, é o próprio Muse quem pensa).

## Consequência prática

Tudo que depender de **tempo** (lembrete semanal, dias até acabar, validade vencendo)
precisa ser **calculado na leitura** e **servido como fila de pendências** para o Muse
consumir quando conversar — nunca como alarme que o servidor dispara sozinho.
É exatamente o desenho do arquivo 03.
