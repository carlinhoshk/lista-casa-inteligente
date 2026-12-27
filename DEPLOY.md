# Deploy na Oracle Cloud Free Tier (2 GB)

Guia da Sprint 4: subir a lista-casa-inteligente numa VM gratuita da Oracle
(compute A1.Flex de 1 OCPU / 2 GB, Ubuntu 22.04+). É um projeto de estudo —
exposto via HTTP puro, sem HTTPS/domínio. Para uso sério, ponha um proxy
reverso (Nginx/Caddy) com TLS na frente.

## 1. Na VM: preparar o terreno

```bash
sudo apt update && sudo apt install -y docker.io docker-compose-v2 git
sudo systemctl enable --now docker
sudo usermod -aG docker $USER  # sair e entrar de novo para o grupo valer

# Swap de emergência (2 GB de RAM é pouco para build+runtime do Java)
sudo fallocate -l 1G /swapfile && sudo chmod 600 /swapfile
sudo mkswap /swapfile && sudo swapon /swapfile
echo '/swapfile none swap sw 0 0' | sudo tee -a /etc/fstab
```

Na **Security List** da VCN (ou nas regras da subnet), libere entrada TCP:
- `22` (SSH);
- `8080` (a API; somente estudo — em produção use 443 via proxy reverso).

## 2. Subir com Docker (caminho recomendado)

```bash
git clone <url-do-repo> lista-casa-inteligente
cd lista-casa-inteligente
cp .env.example .env        # ajuste se quiser ligar a IA (perfil ai)
docker compose up -d --build
docker compose logs -f app  # acompanhar o boot
curl http://localhost:8080/api/saude
```

O container já roda com perfil `prod` (sem console H2), heap de 512 MB,
coletor serial (SerialGC) e teto de 768 MB. Os dados ficam no volume
`casa-data` — `docker compose down` **não** apaga; `down -v` apaga tudo.

Teste rápido de fumaça:

```bash
curl -X POST http://localhost:8080/api/casas \
  -H 'Content-Type: application/json' -d '{"nome":"Casa Teste","orcamentoMensal":1500}'
curl http://localhost:8080/api/casas/1/resumo
```

## 3. Alternativa: jar + systemd (sem Docker)

```bash
mkdir -p /opt/lista-casa/data
cp target/lista-casa-inteligente-0.0.1-SNAPSHOT.jar /opt/lista-casa/app.jar
sudo cp deploy/lista-casa.service /etc/systemd/system/
sudo systemctl daemon-reload && sudo systemctl enable --now lista-casa
journalctl -u lista-casa -f
```

## 4. Ligar o Spring AI (opcional, Sprint 3)

O jar padrão **não** inclui o starter de modelo (economia de memória). Para usar IA:

```bash
mvn -Pai -DskipTests package        # inclui spring-ai-starter-model-openai
# no .env da VM: SPRING_PROFILES_ACTIVE=prod,ai e AI_API_KEY=<chave>
docker compose up -d --build        # se for Docker, baixe o jar no build com -Pai (ver Dockerfile)
```

Sem chave/rede/modelo, o `IaAssistenteCasa` cai graciosamente para o contexto
bruto da casa — a API nunca quebra por causa da IA.

## 5. Operação mínima

| Tarefa | Comando |
|---|---|
| Ver logs | `docker compose logs -f app` |
| Status/saúde | `curl http://localhost:8080/api/saude` |
| Reiniciar | `docker compose restart app` |
| Atualizar código | `git pull && docker compose up -d --build` |
| Backup dos dados | `docker run --rm -v lista-casa-inteligente_casa-data:/data -v $PWD:/backup alpine cp -r /data/casa* /backup/` |
| Uso de memória | `docker stats` |
