# Lista de Compras Inteligente da Casa 🛒🏠

Backend de estudo em **Spring Boot + Spring AI** para uma casa com **3 moradores**:
cada pessoa tem o seu Muse, e os três Muses compartilham **o mesmo estado** —
lista de compras, despensa, última descrição dos produtos e compras — através
deste servidor, sem expor motivos privados entre eles.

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
├── mcp/         🔔 Sino: CasaMcpFerramentas (15 tools), FiltroSegurancaMcp,
│                DesafioMuseController (/.well-known/muse-challenge/*)
├── assistente/  Assistente por regras (!ai) e via ChatClient (perfil ai)
├── service/     regras de negócio (fonte única dos dois canais)
├── model/       entidades JPA + enums (CategoriaItem, StatusProduto, ...)
├── repository/  Spring Data
└── dto/ exception/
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
./mvnw test                  # suíte completa (26 testes)
./mvnw spring-boot:run       # dev: REST sem chaves, console H2 em /h2-console
curl localhost:8080/api/saude
curl localhost:8080/v3/api-docs
```

Modos (perfis Spring × perfis Maven):

| Modo | Comando | O que liga |
|---|---|---|
| Dev padrão | `./mvnw spring-boot:run` | REST livre para teste, assistente por regras |
| IA opcional | `./mvnw -Pai package` + `SPRING_PROFILES_ACTIVE=ai AI_API_KEY=...` | `ChatClient` OpenAI-compatible (Meta Model API etc.) |
| MCP local | `./mvnw package` + `SPRING_PROFILES_ACTIVE=mcp MCP_API_KEY=...` | endpoint `/mcp` com 15 tools |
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

## Limites honestos e próximos passos

- O servidor **não acorda o Muse** e não faz push: rotina é fila puxada na conversa.
- Previsão de duração ainda é **estimativa** (consome `consumoDiarioEstimado`);
  histórico de baixas/preços por item é o próximo passo natural.
- MCP oficial depende de verificação de empresa + fila da Meta (meses, sem SLA).
- Paridade MCP parcial: nota fiscal e assistente ainda só existem no Balcão.

Documentação detalhada: **[docs/integracao-muse/](docs/integracao-muse/README.md)** ·
guia do morador: **[docs/USUARIO-MUSE.md](docs/USUARIO-MUSE.md)** ·
portal/MCP: **[docs/muse-connector.md](docs/muse-connector.md)**.
