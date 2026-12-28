# 04 — Melhorando a integração (roadmap)

Ordem pensada pelo que destrava valor para os 3 moradores primeiro. O backend
continua sendo um só; cada item lista o reflexo no Balcão (REST) e no Sino (MCP).

## Sprint 9 — Memória operacional (base de tudo)

- `ItemDespensa`: `ultimaDescricao`, `statusProduto` (CHEIO/METADE/QUASE_ACABANDO/ACABOU/VENCENDO),
  `descricaoAtualizadaEm`, `descricaoPor`, `descricaoFonte`; `validade` e `dataUltimaCompra` preenchíveis.
- `MovimentacaoEstoque`: compra, consumo, ajuste por foto/fala, perda — cada uma com autor, data e origem.
- `CompraItem` + data de emissão na compra importada: histórico de preço pesquisável.
- Estimativa: `consumoDiarioEstimado` informado **ou** média das baixas (14/30 dias);
  respostas calculadas: `diasRestantes`, `dataPrevistaAcabar`, `dataPrevistaRepor`.

## Sprint 10 — Uma chamada de contexto para o Muse

- `GET /api/casas/{id}/contexto-museu` (nome interno a decidir): casa, resumo,
  itens priorizados da rotina, descrições recentes e sugestões — um payload só,
  para o Muse gastar poucas chamadas e poucos tokens da VM.
- `GET /api/casas/{id}/rotina-semana`: a fila do arquivo 03.
- `POST /api/casas/{id}/despensa/{itemId}/descricao`: o Muse dos 3 moradores
  atualiza a ficha do produto (texto + status + fonte).
- `POST /api/casas/{id}/despensa/{itemId}/consumo`: baixa com autor — alimenta a média.

## Espelhar no Sino (MCP) sem duplicar lógica

A regra é service único, dois adaptadores. Para paridade:

- novas tools finas sobre os mesmos services (`get_rotina_semana`,
  `registrar_descricao_produto`, `registrar_consumo`, `importar_nota_url`);
- as descrições das ferramentas (@McpTool) passam a explicar **quando** usar cada uma
  (“use na revisão semanal”, “confirme antes de baixar estoque”).
- REST continua sendo o canal dos custom connectors da família; MCP, portal/dev.

## Personalidade dos 3 Muses (sem código novo)

Instrução igual para as 3 contas (arquivo 03): revisar pela fila do servidor,
uma pergunta simples por vez, nunca apagar estoque sem confirmação, e registrar
toda resposta como descrição com autor. A memória de cada Muse guarda *o hábito*;
o backend guarda *os fatos*.

## O que não vale a pena agora

- OCR próprio na VM (a nota se resolve pela consulta oficial; geladeira/armário
  quem interpreta é a visão do Muse);
- push/agendamento acordando o Muse (não existe no produto);
- banco vetorial/ML local na VM de 1 GB;
- permissões finas por morador antes de validar uso real (chave única da casa basta no estudo).
