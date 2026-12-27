# Do estudo ao Muse Network: mapa de integração

Este documento traduz a API atual nos conceitos do Muse Connector Platform
(ver `platform.muse.ai/docs`) — é um **plano de estudo**, não uma submissão.

## Premissas

- Não há API pública do protocolo Muse Network (a conversa entre Muses é
  VM-a-VM, criptografada, sem relay). O que um terceiro integra é um
  **connector** (servidor MCP ou API REST/OpenAPI) que o Muse de cada
  usuário chama como ferramenta.
- Cada morador conecta a MESMA casa; o connector usa OAuth 2.0 (com opção
  read-only) e cada chamada é escopada ao `casaId` autorizado.
- As regras de compartilhamento de cada conexão (o coração do Muse Network)
  continuam a cargo do Muse — nosso backend só recebe chamadas já aprovadas
  pelas regras do usuário. Nosso papel é nunca devolver dado além do pedido.

## Endpoints atuais → tools do connector

| Tool (nome sugerido) | Endpoint atual | Classe | Observação |
|---|---|---|---|
| `get_resumo_lista` | `GET /api/casas/{id}/resumo` | Read | Total estimado × orçamento — resposta curta, ideal p/ agente |
| `listar_itens_por_corredor` | `GET /api/casas/{id}/itens/ordenados` | Read | Já ordenado p/ compras no mercado |
| `listar_despensa` | `GET /api/casas/{id}/despensa` | Read | Estoque atual |
| `sugerir_reposicao` | `GET .../despensa/sugestoes` | Read | O que está acabando |
| `adicionar_item_lista` | `POST .../itens` | Write | Assinado pelo morador (moradorId) |
| `marcar_item_comprado` | `PATCH .../itens/{id}/comprado` | Write | Uso no corredor do mercado |
| `aceitar_sugestao_reposicao` | `POST .../sugestoes/{id}/adicionar` | Write | Confirmação humana da sugestão |
| `propor_item_negociado` | `POST .../agentes/propor` | Write | A negociação entre agentes (Sprint 2) |
| `perguntar_assistente_casa` | `POST .../assistente/perguntar` | Read* | *no modo regras é read-only; com IA, idem (só responde) |
| `fechar_pedido_mercado` | *(futuro)* | **Sensitive write** | Checkout com aprovação a cada uso, nunca "sempre permitir" |

## O que falta para submeter um connector real

1. **Empresa operadora** com verificação (KYB via Persona), email do domínio
   do endpoint e aceite dos Connector Terms — pessoa física sem empresa
   hoje não tem caminho no portal.
2. **Servidor MCP HTTPS público** (ou API + OpenAPI) com o arquivo de
   verificação `/.well-known/muse-challenge/<token>` servido no host.
3. **OAuth 2.0 com PKCE** oferecendo escopo read-only opcional + conta de
   teste dedicada para os revisores, sem SMS/magic link.
4. **Política de privacidade** consistente com o questionário de dados
   (o que entra, onde fica — nossa VM/brasil, retenção e exclusão).
5. Revisão em 3 etapas: risco → tools → QA ponta a ponta. Tools sensíveis
   (comprar) exigem aprovação humana a cada uso.

## Sharing rules sugeridas (exemplo por conexão)

- Partner/cônjuge: pode compartilhar despensa completa, restrições e histórico.
- Colega de república: só livre/ocupado de tarefas e itens da lista comum;
  restrições apenas pelo rótulo público (ex.: "sem lactose").
- Nunca compartilhar: `motivoPrivado` de restrições (nossa entidade nem o
  expõe nas DTOs — é a garantia por construção deste estudo).

## Próximos passos de estudo

1. Expor um servidor MCP fino sobre os services atuais (Spring AI MCP server
   não entra no jar padrão; seria um módulo/perfil `mcp` separado).
2. Autenticação por casa (token por household) antes de qualquer exposição.
3. Fechar pedido via API de um supermercado parceiro (sensitive write) —
   só depois de 1–2 validados com usuários reais.
