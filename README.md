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
