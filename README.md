# Lista de Compras Inteligente da Casa 🛒🏠

Projeto de **estudo** em Spring Boot + Spring AI que simula a coordenação de dois
assistentes pessoais (como o Muse Network da Meta) montando **uma** lista de compras
compartilhada — sem que um morador precise expor dados privados ao outro.

> Restrição de projeto: rodar numa **VM Oracle Cloud Free Tier de 2 GB de RAM**, por isso
> monólito, H2 em arquivo, sem banco externo/Redis, e heap limitado a 512 MB.

## Sprints

| Sprint | Entrega |
|---|---|
| 0 | Fundação: pom, configuração leve para VM, endpoint `/api/saude` |
| 1 | Domínio: casa, moradores, lista de compras e despensa (API REST + JPA) |
| 2 | Inteligência sem IA externa: estimativa de total, ordem por corredor, sugestão de reposição e negociação entre agentes simulados respeitando privacidade |
| 3 | Spring AI: assistente da casa com `ChatClient` (perfil `ai`) e fallback por regras (perfil padrão) |
| 4 | Deploy na Oracle Free Tier (systemd/Docker) e mapa de endpoints → tools de um futuro connector do Muse |

## Como rodar localmente

```bash
# JDK 21 + Maven 3.9+
mvn spring-boot:run
# ou, depois de empacotar:
mvn -q package -DskipTests
java -XX:+UseSerialGC -Xmx512m -jar target/lista-casa-inteligente-0.0.1-SNAPSHOT.jar
```

- API: http://localhost:8080/api/saude
- Console H2 (estudo): http://localhost:8080/h2-console (jdbc:h2:file:./data/casa)

## Uso com IA de verdade (opcional)

```bash
mvn -Pai -q package -DskipTests
AI_API_KEY=... AI_BASE_URL=https://api.meta.ai/v1 AI_MODEL=muse-spark-1.3 \
  SPRING_PROFILES_ACTIVE=ai \
  java -Xmx512m -jar target/lista-casa-inteligente-0.0.1-SNAPSHOT.jar
```

Sem o perfil `ai`, o assistente usa regras locais (não chama nenhuma IA externa e não gasta tokens).

## Deploy na Oracle (2 GB)

Ver **[DEPLOY.md](DEPLOY.md)**: Docker Compose (recomendado) ou jar + systemd,
com heap de 512 MB, swap de emergência e dados em volume. Resumo:

```bash
cp .env.example .env
docker compose up -d --build
curl http://localhost:8080/api/saude
```

## Endpoints principais

| Método | Rota | Para quê |
|---|---|---|
| POST | `/api/casas` | Criar a casa (household compartilhado) |
| POST | `/api/casas/{id}/moradores` | Cadastrar morador e restrições (motivo privado não vaza) |
| POST | `/api/casas/{id}/itens?moradorId=` | Adicionar item à lista |
| GET | `/api/casas/{id}/itens/ordenados` | Pendentes agrupados pela ordem dos corredores |
| GET | `/api/casas/{id}/resumo` | Total estimado × orçamento mensal |
| POST | `/api/casas/{id}/despensa` | Lançar item na despensa |
| GET | `/api/casas/{id}/despensa/sugestoes` | O que está acabando e não está na lista |
| GET | `/api/casas/{id}/rotina-semana` | Fila semanal de checagem (o Muse puxa; servidor não faz push) |
| PATCH | `/api/casas/{id}/despensa/{itemId}/descricao` | Última Descrição do Produto (texto + status + fonte) |
| POST | `/api/casas/{id}/agentes/propor` | Negociação simulada entre agentes dos moradores |
| POST | `/api/casas/{id}/assistente/perguntar` | Chat com o assistente (regras ou IA) |
| GET | `/v3/api-docs` | OpenAPI do Balcão (público) — é isto que os custom connectors consomem |
| POST | `/mcp` | Sino do Portal (MCP, 13 tools) p/ portal oficial e clientes MCP — perfil `mcp` + `MCP_API_KEY` |

## Balcão da Casa (REST) × Sino do Portal (MCP)

Dois nomes de estudo para não confundir os canais — **o backend é um só**:

| | 🛒 **Balcão da Casa (REST)** | 🔔 **Sino do Portal (MCP)** |
|---|---|---|
| Onde mora | `controller/` (atendentes) + `balcao/` (cadeado + vitrine OpenAPI) | `mcp/` (`CasaMcpFerramentas`, cadeado próprio, desafio do host) |
| Transporte | HTTP/JSON em `/api/**` + `/v3/api-docs` | Streamable HTTP em `/mcp` |
| Quem chama | **Muse de cada morador**, via *custom connector* privado criado no app dele | Portal oficial de connectors e clientes MCP locais (Muse Code, Inspector) |
| Chave | `CASA_API_KEY` (header `X-API-Key`) — em prod sem ela, `/api/**` = 503 | `MCP_API_KEY` (Bearer ou `X-API-Key`) — sem ela, `/mcp` = 503 |
| Precisa de aprovação da Meta? | Não (connector privado da conta) | Sim, para listar no diretório (meses de fila) |

Regra de bolso: **família usando hoje → Balcão; publicação oficial → Sino.**

## Rota para o Muse Network

O desenho de como estes endpoints virariam tools de um connector do Muse
(incluindo o que falta: OAuth, verificação da empresa, sensitive writes)
está em **[docs/muse-connector.md](docs/muse-connector.md)**.

Para o morador usar no dia a dia (um único prompt) e para o desenho completo
de memória/rotina semanal, ver **[docs/USUARIO-MUSE.md](docs/USUARIO-MUSE.md)**
e **[docs/integracao-muse/](docs/integracao-muse/README.md)**.
