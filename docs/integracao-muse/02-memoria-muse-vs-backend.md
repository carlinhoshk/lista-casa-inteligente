# 02 — Memória: Muse × backend

## Quem guarda o quê

| Informação | Muse (conta de cada pessoa) | Backend (VM) |
|---|---|---|
| Preferências de conversa (“me pergunte na sexta”) | ✅ rotina/personalidade da conta | só se for virar regra/configuração |
| Credencial do connector | ✅ cofre seguro do Muse | a chave gerada/verificada no servidor |
| Estoque, preços, compras, descrições dos produtos | ❌ (no máximo, trecho de conversa) | ✅ **fonte única da casa** |
| O que os outros 2 moradores fizeram | ❌ cada Muse só vê a própria conversa | ✅ todos leem o mesmo estado |

Regra de ouro: **memória do Muse é individual e opaca; banco é compartilhado e consultável.**
Se algo precisa ser encontrado de novo, sobrevivido entre pessoas ou exibido em tabela,
tem que morar no backend.

## A ideia: “Última Descrição do Produto”

Um caderninho por produto, atualizado pelos Muses dos 3 moradores em nome deles:

```text
ItemDespensa (campos propostos)
  ultimaDescricao       "Metade do pacote, aberto, no armário alto"
  statusProduto         CHEIO | METADE | QUASE_ACABANDO | ACABOU | VENCENDO
  descricaoAtualizadaEm 2026-12-28 19:40
  descricaoPor          morador_id / nome ("Maria")
  descricaoFonte        FALA_USUARIO | FOTO_GELADEIRA | FOTO_ARMARIO | NOTA_FISCAL | INFERENCIA_MUSE
```

- O texto livre guarda o contexto que número não guarda (“o pote está aberto”, “comprei do mercado X”).
- O `statusProduto` estruturado permite filtro e ordenação (o texto livre, não).
- Cada atualização também gera um registro no histórico (autor + data + antes/depois),
  para ninguém perder o que o outro falou.

## Como os Muses usam isso

1. **Antes de perguntar de novo**, o Muse lê a descrição: “o café já estava quase acabando ontem — vou confirmar só se necessário”.
2. **Ao aprender algo**, qualquer Muse dos 3 escreve na mesma ficha (com seu nome de autor) — os outros enxergam na próxima conversa.
3. **Em buscas**, “cadê o detergente?” vira leitura da ficha + estoque, não chute.

Sem essa ficha, cada Muse perguntaria como se fosse a primeira vez — e as respostas
dos moradores se perderiam em conversas privadas separadas.
