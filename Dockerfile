# syntax=docker/dockerfile:1
# Build em duas etapas: compila com Maven+JDK 21 e roda só com o JRE (imagem final pequena).

FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
# Baixa as dependências em camada separada (cache eficiente entre builds)
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B -DskipTests package

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Usuário sem privilégios dentro do container
RUN addgroup -S app && adduser -S app -G app
COPY --from=build /build/target/lista-casa-inteligente-0.0.1-SNAPSHOT.jar app.jar
RUN mkdir -p /app/data && chown -R app:app /app
USER app

# JVM econômica para caber nos 2 GB da Oracle: coletor serial (menos overhead)
# e heap máximo de 512 MB. JAVA_OPTS pode ser sobrescrito no docker-compose.
ENV JAVA_OPTS="-XX:+UseSerialGC -Xmx512m -Djava.security.egd=file:/dev/./urandom"
EXPOSE 8080

# Prova de vida: o /api/saude da Sprint 0 aponta para cá.
HEALTHCHECK --interval=30s --timeout=5s --start-period=40s --retries=3 \
  CMD wget -qO- http://127.0.0.1:8080/api/saude >/dev/null 2>&1 || exit 1

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
