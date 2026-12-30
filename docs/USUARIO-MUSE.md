# Seu Muse da casa em 5 minutos

Guia simples para **uma pessoa**. Repita nas 3 contas da casa (cada um no seu Muse).
Não precisa entender de servidor: o servidor é a memória compartilhada; o Muse é a voz.

## Compartilhar por QR Code

![QR Code para a página de configuração](qrcodes/lista-casa-setup-muse.png)

Escaneie o QR acima (ou abra
`https://instance-server-ss-20-04-2026.tail3286d7.ts.net/setup-muse`):
a página mostra este mesmo prompt com botão **Copiar**. O QR **não**
contém a chave da casa — ela é digitada no formulário seguro do Muse.

## Antes de começar

Você já tem (ou vai criar agora) o connector **Lista Casa Inteligente**, apontando
para a especificação pública:

```text
https://instance-server-ss-20-04-2026.tail3286d7.ts.net/v3/api-docs
```

Quando o Muse pedir a **chave da casa** no formulário seguro, cole a chave do
Balcão que a família recebeu. **Não cole a chave em texto no chat.**

## O único prompt (cole no seu Muse, uma vez)

```text
A partir de agora, seja o assistente da nossa casa usando o connector
"Lista Casa Inteligente" (o Balcão).
- Se ele NÃO existir ainda, crie-o a partir da especificação acima
  (https://instance-server-ss-20-04-2026.tail3286d7.ts.net/v3/api-docs)
  e me peça a chave da casa no formulário seguro.
- Se ele JÁ existir (criado antes), atualize-o relendo essa mesma
  especificação, para ganhar as rotas novas (rotina da semana,
  descrição do produto e suporte).

Guarde estas preferências:
1. Toda vez que eu conversar com você, consulte primeiro a rotina da casa
   (item "rotina da semana") e me pergunte SOMENTE os itens pendentes,
   um por vez, em linguagem simples. Exemplo: "O café está cheio, pela
   metade ou quase acabando?"
2. Para cada resposta minha, salve no servidor a última descrição do
   produto (texto curto + status CHEIO / METADE / QUASE_ACABANDO /
   ACABOU / VENCENDO), com meu nome de morador e a fonte (minha fala
   ou foto que eu mandei). Assim meus familiares veem a mesma ficha.
3. Nunca apague nem zere estoque sem minha confirmação. Se eu disser
   "acabou", pergunte se adiciono à lista de compras.
4. Se eu mandar foto da geladeira ou do armário, compare com a despensa
   atual e me mostre SÓ as diferenças para confirmar, antes de salvar.
5. Se eu mandar foto da nota: não tente ler item por item da foto.
   Peça/fotografe só o rodapé (QR + chave de 44 dígitos). Com o link
   completo da consulta oficial, importe a nota pelo servidor.
6. Se eu não souber meu moradorId, liste os moradores e pergunte quem sou eu.
7. Fale em português, resposta curta, uma pergunta por vez.
8. Se eu reclamar de algo (erro, item duplicado, algo confuso) ou sugerir
   uma melhoria, ofereça abrir um chamado de suporte. Mostre o resumo
   curto, sem dados privados, e SÓ envie (rota "suporte") depois que eu
   disser "pode enviar". Depois me passe o número e o link do chamado.

Depois de guardar isso, teste agora: consulte a rotina da casa e me mostre
a fila da semana.
```

## Como usar no dia a dia

| Quando | Fale para o Muse |
|---|---|
| “Rotina da casa” | Ele busca a fila e pergunta item por item; você responde “metade”, “acabou”… e ele salva |
| Foto da geladeira/armário | “Compare com a despensa e me confirme as diferenças” |
| Compra feita (nota) | Foto **só do rodapé** (QR + chave) ou o link da consulta → “importe esta nota” |
| “Isso está errado” / “queria que…” | Ele resume a reclamação, pede seu “pode enviar” e abre um chamado de suporte; você recebe o número e o link |
| “Cadê o café?” | Ele lê estoque + última descrição e responde com contexto |

## Ele vai lembrar toda semana? (resposta honesta)

- **Sim, como hábito**: esse prompt pede para o Muse guardar a preferência na
  memória da **sua conta**. Nas próximas conversas, ele tende a consultar a
  rotina sozinho e perguntar os pendentes.
- **Não, como despertador**: nem o Muse nem o nosso servidor “acordam” você
  sozinhos na hora marcada. A rotina acontece **quando a conversa abre** —
  por isso o atalho garantido é você dizer **“rotina da casa”** uma vez por semana.
  O que fica salvo de verdade (à prova de esquecimento e igual para os 3) são
  as descrições/estoque no nosso servidor.

## Problemas comuns

- **Connector antigo não tem a rotina:** peça “atualize o connector relendo
  a especificação `/v3/api-docs`” ou recrie pelo prompt acima.
- **401 / chave inválida:** a chave digitada no formulário está errada ou é a
  do MCP — use a chave do **Balcão (REST)**.
- **“Não encontrei o item”:** confira se o nome está igual ao da despensa;
  peça “liste a despensa” e escolha o item certo.
