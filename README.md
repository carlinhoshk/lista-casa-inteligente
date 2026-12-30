<p align="center">
  <img src="https://muse.ai/images/favicon/app-squiggle.svg" width="72" alt="Muse — agente pessoal de IA da Meta">
</p>

<h1 align="center">ListaCasa Inteligente × Muse</h1>

<p align="center">
  <strong>Três pessoas, três Muses, uma só memória da casa.</strong><br>
  Lista de compras, despensa, rotina semanal e notas — conversando com o
  <strong>Muse da Meta</strong> de cada morador, sem expor dados privados entre eles.
</p>

<p align="center">
  <a href="https://github.com/carlinhoshk/lista-casa-inteligente/actions/workflows/ci.yml"><img src="https://github.com/carlinhoshk/lista-casa-inteligente/actions/workflows/ci.yml/badge.svg" alt="CI"></a>
  <a href="https://github.com/carlinhoshk/lista-casa-inteligente/actions/workflows/suporte-projeto.yml"><img src="https://github.com/carlinhoshk/lista-casa-inteligente/actions/workflows/suporte-projeto.yml/badge.svg" alt="Suporte → Project"></a>
  <img src="https://img.shields.io/badge/Meta%20Muse-0082FB?style=for-the-badge&amp;logo=meta&amp;logoColor=white" alt="Meta Muse">
  <img src="https://img.shields.io/badge/MCP-Streamable%20HTTP-0064E0?style=for-the-badge" alt="MCP Streamable HTTP">
  <img src="https://img.shields.io/badge/REST-OpenAPI-6DB33F?style=for-the-badge&amp;logo=spring&amp;logoColor=white" alt="REST OpenAPI">
  <img src="https://img.shields.io/badge/Java%2021-ED8B00?style=for-the-badge&amp;logo=openjdk&amp;logoColor=white" alt="Java 21">
  <img src="https://img.shields.io/badge/Spring%20Boot%203.5-6DB33F?style=for-the-badge&amp;logo=springboot&amp;logoColor=white" alt="Spring Boot 3.5">
  <img src="https://img.shields.io/badge/Spring%20AI%201.1-5A9FF5?style=for-the-badge&amp;logo=spring&amp;logoColor=white" alt="Spring AI 1.1">
  <img src="https://img.shields.io/badge/Docker-Oracle%20Free%20Tier-2496ED?style=for-the-badge&amp;logo=docker&amp;logoColor=white" alt="Docker na Oracle Free Tier">
  <img src="https://img.shields.io/badge/GitHub%20Actions-CI%20%2B%20Suporte-2088FF?style=for-the-badge&amp;logo=githubactions&amp;logoColor=white" alt="GitHub Actions">
  <img src="https://img.shields.io/badge/GitHub%20Projects-Suporte-181717?style=for-the-badge&amp;logo=github&amp;logoColor=white" alt="GitHub Projects">
  <img src="https://img.shields.io/badge/Tailscale-Funnel-242424?style=for-the-badge&amp;logo=tailscale&amp;logoColor=white" alt="Tailscale Funnel">
  <img src="https://img.shields.io/badge/License-MIT-yellow?style=for-the-badge" alt="Licença MIT">
</p>

## 🧭 O que este projeto demonstra

Um produto real, usado por uma família, que também serve de vitrine de quatro áreas:

| Área | O que está feito aqui | Onde ver |
|---|---|---|
| **🤖 IA** | Integração com o **Muse da Meta** (visão + conversa), Spring AI com `ChatClient` opcional, memória compartilhada fora do modelo, confirmação humana antes de gravar | [Por que o Muse é o centro](#-por-que-o-muse-é-o-centro), [docs/integracao-muse](docs/integracao-muse/README.md) |
| **🔌 MCP** | Servidor MCP (Streamable HTTP) com **16 tools**, autenticação por chave, desafio de verificação do host e paridade com o REST | [Balcão × Sino](#-balcão-rest--sino-mcp), [docs/muse-connector.md](docs/muse-connector.md) |
| **☁️ Infra** | Monólito em **VM Oracle Free Tier de 952 MiB**, container com limite de memória, volume persistente, HTTPS via Tailscale Funnel sem abrir porta, falha fechada sem chave | [Deploy atual](#deploy-atual-oracle-cloud-free-tier), [DEPLOY.md](DEPLOY.md) |
| **🎧 Suporte** | Chamados como issues do GitHub, board no **GitHub Projects**, template de formulário, labels de gravidade/origem e automação por Actions | [Suporte e automação](#-suporte-e-automação-github-actions) |

## ✨ Por que o Muse é o centro

Backend em **Spring Boot + Spring AI** feito para viver atrás do **Muse da Meta**:
cada morador tem o seu Muse, e os três compartilham **o mesmo estado** — lista de
compras, despensa, última descrição dos produtos e compras — através deste servidor.

- **Muse no app de cada morador (hoje):** custom connector privado criado a partir
  do OpenAPI do **Balcão REST** — sem aprovação da Meta, sem publicar nada.
- **Rotina semanal conversacional:** o Muse consulta a fila da casa, pergunta um
  item por vez (“cheio, metade ou quase acabando?”) e salva a resposta na ficha
  compartilhada do produto. O servidor não acorda o Muse — a conversa puxa a fila.
- **Visão do Muse, memória do servidor:** foto da geladeira/armário vira proposta
  de ajuste confirmada; foto da nota vira importação pela consulta oficial (QR/chave),
  sem OCR frágil no corpo da nota.
- **MCP pelo Sino:** o mesmo backend exposto via Model Context Protocol para o
  portal oficial de connectors e para clientes MCP locais (Muse Code, Inspector).
- **Privacidade por construção:** restrições alimentares trafegam só pelo rótulo
  público (“sem glúten”); o motivo privado nunca sai nas DTOs.

> Novo por aqui? Escaneie o QR em [docs/USUARIO-MUSE.md](docs/USUARIO-MUSE.md),
> cole **um único prompt** no seu Muse e diga **“rotina da casa”**.

> Restrições reais do projeto: rodar numa VM Oracle Cloud Free Tier de ~1 GB
> (952 MiB úteis), monólito único, H2 em arquivo, heap limitado e custo zero de
> IA no servidor. Quem “pensa” é o Muse de cada morador; o servidor guarda os fatos.

![QR Code de configuração](docs/qrcodes/lista-casa-setup-muse.png)

## Ecossistema atual com Muse

```mermaid
flowchart TB
    subgraph Casa["Casa - 3 pessoas"]
        P1["Morador A<br/>Muse proprio"]
        P2["Morador B<br/>Muse proprio"]
        P3["Morador C<br/>Muse proprio"]
    end
    subgraph Meta["Meta (nuvem)"]
        CR["Custom connector REST<br/>privado por conta"]
        MP["Portal de connectors<br/>MCP oficial"]
    end
    subgraph VM["VM Oracle"]
        FUN["Tailscale Funnel<br/>HTTPS publico"]
        subgraph APP["Spring Boot :8080 (localhost)"]
            BAL["Balcao da Casa - REST<br/>/api e /v3/api-docs<br/>chave CASA_API_KEY"]
            SINO["Sino do Portal - MCP<br/>/mcp Streamable HTTP<br/>chave MCP_API_KEY"]
            SVC["Services - regras unicas"]
            SDB[("H2 em arquivo<br/>volume lista-casa-data")]
            BAL --> SVC
            SINO --> SVC
            SVC --> SDB
        end
        FUN --> BAL
        FUN --> SINO
    end
    P1 --> CR
    P2 --> CR
    P3 --> CR
    CR --> FUN
    MP --> FUN
```

Leitura do desenho:

- **Balcão (REST)** é o canal da família: cada morador cria um *custom connector*
  privado no seu Muse a partir do OpenAPI. Sem aprovação da Meta.
- **Sino (MCP)** é o canal de publicação/dev: o mesmo backend, com tools descobertas
  via `tools/list`. Portal oficial exige registro/empresa; clientes locais, não.
- **Funnel** publica os dois canais em HTTPS sem abrir porta no firewall da VM.
  O container escuta só em `127.0.0.1:8080`.
- **QR Code** (acima) abre `/setup-muse`: página pública **sem chave**, com o prompt
  para copiar. A chave é digitada só no formulário seguro do Muse de cada pessoa.

## 🛒 Balcão (REST) × 🔔 Sino (MCP)

Dois adaptadores, um backend só:

| | Balcão — REST | Sino — MCP |
|---|---|---|
| Código | `controller/` + `balcao/` | `mcp/` |
| Endpoints | `/api/**`, `/v3/api-docs`, `/setup-muse` | `/mcp` (Streamable HTTP) |
| Quem chama | Muse de cada morador (custom connector) | Portal oficial; Muse Code/OpenCode/Inspector |
| Descoberta | OpenAPI estático | `initialize` + `tools/list` dinâmico |
| Retorno | JSON estruturado | texto curto por tool |
| Credencial | `CASA_API_KEY` (`X-API-Key`/Bearer) | `MCP_API_KEY` (Bearer/`X-API-Key`) |
| Aprovação Meta | nenhuma (privado por conta) | necessária para o diretório (fila de meses) |

Regra de bolso: **família usando hoje → Balcão; publicação oficial → Sino.**

### O que dá para fazer em cada canal

| Capacidade | REST | MCP |
|---|:-:|:-:|
| Casa e moradores (restrição só pelo rótulo público) | ✅ | ✅ |
| Lista: adicionar, listar, ordenar por corredor, resumo/orçamento | ✅ | ✅ |
| Marcar comprado / remover item | ✅ | ✅ marcar · ❌ remover |
| Despensa: criar, listar, ajustar quantidade | ✅ | ✅ |
| Sugestão de reposição e aceitar sugestão | ✅ | ✅ |
| Última Descrição + status do produto | ✅ | ✅ (`registrar_descricao_produto`) |
| Rotina semanal (fila de checagem) | ✅ | ✅ (`get_rotina_semana`) |
| Negociação entre agentes respeitando restrições | ✅ | ✅ |
| Nota pelo rodapé (validar chave / importar URL do QR) | ✅ | ❌ (roadmap) |
| Assistente da casa (regras ou IA) | ✅ | ❌ |
| Abrir chamado de suporte (vira issue marcada `origem:muse`) | ✅ | ✅ (`abrir_chamado_suporte`) |
| Health check público | ✅ | — |

## Fluxos principais

Resumos curtos — diagramas completos em [docs/diagramas.md](docs/diagramas.md):

- **Rotina semanal:** o Muse consulta `GET /rotina-semana`, pergunta um item por vez
  (“cheio, metade ou quase acabando?”) e salva a **Última Descrição** no servidor.
  O servidor não faz push — a fila é calculada na leitura.
- **Nota pelo rodapé (sem OCR):** foto só do rodapé (QR + chave) → valida a chave →
  importa pela URL oficial do QR; a mesma chave de novo retorna 409.
- **Geladeira/armário:** o Muse compara a foto com a despensa, propõe só as
  diferenças e só salva após confirmação.

Privacidade: `Restricao.motivoPrivado` existe no banco, mas nenhuma DTO pública
o expõe — só o rótulo público.

## Estrutura do projeto

```text
src/main/java/br/com/casalista/lista/
├── balcao/      CadeadoBalcaoFiltro · VitrineBalcaoOpenApiConfig
│                NotaFiscalRodapeService · PaginaSetupMuseController (/setup-muse)
├── controller/  REST (atendentes do Balcão): casas, moradores, itens, despensa,
│                resumo/rotina, agentes, assistente, nota fiscal, saúde
├── mcp/         🔔 Sino: CasaMcpFerramentas (16 tools), FiltroSegurancaMcp,
│                DesafioMuseController (/.well-known/muse-challenge/*)
├── assistente/  Assistente por regras (!ai) e via ChatClient (perfil ai)
├── service/     regras de negócio (fonte única dos dois canais)
├── model/       entidades JPA + enums (CategoriaItem, StatusProduto, ...)
├── repository/  Spring Data
└── dto/ exception/
.github/
├── workflows/   ci.yml (testes) · suporte-projeto.yml (issue → card)
└── ISSUE_TEMPLATE/  chamado-suporte.yml (formulário de suporte)
docs/
├── USUARIO-MUSE.md          guia de 1 prompt para o morador
├── integracao-muse/         desenho detalhado Muse × backend
├── muse-connector.md        mapa de tools p/ o portal oficial
└── qrcodes/                 QR da página de configuração
DEPLOY.md                    subir na Oracle (Docker ou jar+systemd)
```

## Como rodar localmente

Pré-requisitos: **JDK 21** e Maven 3.9+ (ou `./mvnw`).

```bash
./mvnw test                  # suíte completa (34 testes)
./mvnw spring-boot:run       # dev: REST sem chaves, console H2 em /h2-console
curl localhost:8080/api/saude
curl localhost:8080/v3/api-docs
```

Modos (perfis Spring × perfis Maven):

| Modo | Comando | O que liga |
|---|---|---|
| Dev padrão | `./mvnw spring-boot:run` | REST livre para teste, assistente por regras |
| IA opcional | `./mvnw -Pai package` + `SPRING_PROFILES_ACTIVE=ai AI_API_KEY=...` | `ChatClient` OpenAI-compatible (Meta Model API etc.) |
| MCP local | `./mvnw package` + `SPRING_PROFILES_ACTIVE=mcp MCP_API_KEY=...` | endpoint `/mcp` com 16 tools |
| Produção | `./mvnw package` + `SPRING_PROFILES_ACTIVE=prod CASA_API_KEY=...` | Balcão trancado, H2 console desligado |

> Sem `CASA_API_KEY`, em `prod` todo `/api/**` (exceto saúde/OpenAPI) responde **503**
> — falha fechada de propósito. Idem para o MCP sem `MCP_API_KEY`.

## Deploy atual (Oracle Cloud Free Tier)

Ver **[DEPLOY.md](DEPLOY.md)**. Resumo do ambiente real:

- VM x86_64 com **952 MiB de RAM** (não 2 GB): container com `--memory=640m`,
  JVM `-Xmx384m -XX:+UseSerialGC` (~240 MiB em uso);
- imagem via Dockerfile multi-stage; pode-se subir por Compose ou jar+systemd;
- dados em volume (`lista-casa-data`) — sobrevive a restart/redeploy;
- **Funnel do Tailscale** publica HTTPS sem abrir porta; o app escuta só em `127.0.0.1:8080`;
- segredos só por variável de ambiente (`.env.example` versionado, `.env` não).

## 🎧 Suporte e automação (GitHub Actions)

O suporte da casa roda dentro do próprio GitHub: o morador reclama para o Muse, o
chamado vira **issue**, e a issue aparece como **card** num board.

| Peça | Arquivo | Estado |
|---|---|---|
| **CI** — roda `./mvnw test` (34 testes, JDK 21 Temurin, cache Maven) em todo push e PR para `main` | [`ci.yml`](.github/workflows/ci.yml) | ✅ funcionando |
| **Formulário de chamado** — tipo, gravidade, relato e contexto; issues em branco desativadas | [`chamado-suporte.yml`](.github/ISSUE_TEMPLATE/chamado-suporte.yml) | ✅ funcionando |
| **Board "Suporte ListaCasa"** (GitHub Projects) — colunas *Novo → Triagem → Em andamento → Resolvido* | Project do repositório | ✅ funcionando |
| **Labels** — `suporte`, `bug`, `sugestão`, `dúvida`, `origem:muse`, `gravidade:alta/média/baixa` | configuração do repositório | ✅ funcionando |
| **Sincronização issue → card** — issue com label `suporte` entra em *Novo*; ao fechar vai para *Resolvido* | [`suporte-projeto.yml`](.github/workflows/suporte-projeto.yml) | ✅ funcionando |
| **Endpoint `POST /api/casas/{id}/suporte`** (+ tool MCP `abrir_chamado_suporte`) — o Muse cria a issue pelo servidor, só após o “pode enviar” do morador | [`suporte/`](src/main/java/br/com/casalista/lista/suporte) | ✅ implementado (liga com `SUPORTE_GITHUB_TOKEN`) |

Decisões que valem citar:

- **Token com o mínimo de poder.** O `GITHUB_TOKEN` padrão não escreve em Projects de
  usuário; o workflow usa um secret dedicado (`PROJECT_TOKEN`) e falha com mensagem
  clara se ele não existir, em vez de falhar em silêncio.
- **GraphQL direto pelo ID do Project.** `gh project --owner` falha com
  `unknown owner type` em token fine-grained; o workflow usa `addProjectV2ItemById` e
  `updateProjectV2ItemFieldValue`, sem consultar o dono da conta.
- **Idempotência.** O workflow pode rodar mais de uma vez sobre a mesma issue sem
  duplicar card; rotular de novo não tira um card de *Triagem*/*Em andamento*, e reabrir uma issue *Resolvida* a devolve para *Novo*.
- **Privacidade no chamado.** O formulário pede para não incluir dados privados
  (como o motivo de uma restrição alimentar), pelo mesmo princípio do resto do sistema.
- **Dá para saber quem abriu.** Chamado do Muse leva o label `origem:muse`, o prefixo
  `[Muse]` no título (visível no card do board) e um aviso no topo do corpo; issue
  aberta à mão não tem nada disso.
- **Texto do morador é dado, não instrução.** Menções `@usuario` são neutralizadas
  (o chamado não notifica ninguém), o relato vai numa citação, há limite de tamanho
  e de **5 chamados por casa por hora**.
- **Token mínimo e falha fechada.** O servidor usa um PAT só com *Issues: read and write*;
  sem `SUPORTE_GITHUB_TOKEN` o endpoint responde 503.
- **Sem push do servidor.** Quem acompanha os chamados é o dono, consultando o board.

## Sprints entregues

| Sprint | Entrega |
|---|---|
| 0 | Fundação: Boot 3.5 + Spring AI 1.1 (BOM), H2 em arquivo, `/api/saude` |
| 1 | Domínio casa/moradores/lista/despensa (REST + JPA) com privacidade por construção |
| 2 | Resumo×orçamento, ordem por corredor, sugestão de reposição, negociação simulada |
| 3 | Assistente Spring AI (perfil `ai`) + fallback por regras |
| 4 | Deploy Oracle (Docker/systemd) e mapa endpoint→tool |
| 5 | MCP Streamable HTTP (`/mcp`, 13 tools) + cadeado por `MCP_API_KEY` |
| 6 | Desafio do host do portal (`.well-known/muse-challenge`) |
| 7 | Balcão trancado (`CASA_API_KEY`) + vitrine OpenAPI `/v3/api-docs` |
| 8 | Nota pelo rodapé (chave + importação pela URL do QR, sem OCR) |
| 9 | Última Descrição do Produto + rotina semanal; MCP sobe para 15 tools |
| 10 | Documentação de integração Muse × backend e guia do usuário (1 prompt) |
| 11 | Página `/setup-muse` + QR Code da família (sem chave embutida) |
| 12 | README de apresentação (system design + diagramas), Maven Wrapper e CI |
| 13 | Apresentação focada no Muse da Meta, badges, licença MIT e base open source |
| 14 | Suporte: board no GitHub Projects, template, labels, workflow issue → card e endpoint/tool que o Muse usa para abrir chamados |

## Limites honestos e próximos passos

- O servidor **não acorda o Muse** e não faz push: rotina é fila puxada na conversa.
- Previsão de duração ainda é **estimativa** (consome `consumoDiarioEstimado`);
  histórico de baixas/preços por item é o próximo passo natural.
- MCP oficial depende de verificação de empresa + fila da Meta (meses, sem SLA).
- Paridade MCP parcial: nota fiscal e assistente ainda só existem no Balcão.

Documentação detalhada: **[docs/integracao-muse/](docs/integracao-muse/README.md)** ·
guia do morador: **[docs/USUARIO-MUSE.md](docs/USUARIO-MUSE.md)** ·
portal/MCP: **[docs/muse-connector.md](docs/muse-connector.md)**.

---

*Muse e Meta são marcas da Meta Platforms, Inc. O ícone ao lado do título é
carregado do site oficial (`muse.ai`) apenas para identificar o produto em
uso nominativo; este projeto não tem afiliação ou endosso da Meta.*
