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

## 4. MCP para testar no Muse (Sprint 5)

O servidor já sobe com MCP ligado (`SPRING_PROFILES_ACTIVE=prod,mcp` no Compose)
e sem custo de modelo de IA — quem chama as tools é o Muse. Na VM:

```bash
export MCP_API_KEY=$(openssl rand -hex 24)   # guarde esta chave!
docker compose up -d --build
curl -s http://localhost:8080/api/saude
```

O endpoint é `POST /mcp` (Streamable HTTP) e exige a chave em
`Authorization: Bearer <MCP_API_KEY>` ou `X-API-Key: <MCP_API_KEY>`.
Sem chave → `401`; sem `MCP_API_KEY` no servidor → `503` (falha fechada).
São 16 tools (`tools/list`): criar casa/morador, resumo, itens por corredor,
despensa, sugestões de reposição, negociação entre agentes etc.

### Suporte: chamados do Muse como issues (Sprint 14)

O Muse abre chamados em `POST /api/casas/{id}/suporte` (REST) ou na tool
`abrir_chamado_suporte` (MCP). O servidor cria a issue no GitHub com os labels
`suporte` e `origem:muse`, e o workflow `suporte-projeto.yml` põe o card em *Novo*.

1. Crie um **PAT fine-grained** só para este repositório, com **Issues: read and write**
   e validade curta (github.com/settings/personal-access-tokens).
2. Entregue ao container como `SUPORTE_GITHUB_TOKEN` (nunca no repositório nem no chat).
3. Sem o token, o endpoint responde `503` — o resto do sistema não é afetado.
4. Limite embutido: 5 chamados por casa por hora (`app.suporte.limite-por-hora`).

### Registrar/testar no Muse — o que dá hoje

1. **Endpoint público em HTTPS é obrigatório para o portal**: o cadastro de
   connector (`platform.muse.ai` → Existing MCP) exige URL HTTPS alcançável
   pelos servidores da Meta. Na VM de estudo, exponha via proxy reverso com
   TLS (Nginx/Caddy + domínio) ou um túnel temporário (ex.: Cloudflare Tunnel)
   apontando para a porta 8080. `http://IP:8080/mcp` **não** registra.
2. No portal: tipo **Existing MCP**, URL `https://<seu-dominio>/mcp`,
   autenticação **API key** com o valor de `MCP_API_KEY`. Quando o portal
   emitir o token do desafio (64 hex), reinicie com
   `MUSE_CHALLENGE_TOKEN=<token> docker compose up -d` — o app serve
   `GET /.well-known/muse-challenge/<token>` em texto puro (Sprint 6).
3. A submissão pede ainda **verificação da empresa** (KYB/Persona), política
   de privacidade consistente e conta de teste — sem empresa aberta, o
   cadastro fica em rascunho/indeferido; o teste prático das tools, porém,
   já pode ser feito hoje com qualquer cliente MCP apontando para o `/mcp`
   (o smoke test com curl está no histórico da Sprint 5).

Para desligar o MCP (VM só com REST): `SPRING_PROFILES_ACTIVE=prod`.

## 5. Ligar o Spring AI (opcional, Sprint 3)

O jar padrão **não** inclui o starter de modelo (economia de memória). Para usar IA:

```bash
mvn -Pai -DskipTests package        # inclui spring-ai-starter-model-openai
# no .env da VM: SPRING_PROFILES_ACTIVE=prod,ai e AI_API_KEY=<chave>
docker compose up -d --build        # se for Docker, baixe o jar no build com -Pai (ver Dockerfile)
```

Sem chave/rede/modelo, o `IaAssistenteCasa` cai graciosamente para o contexto
bruto da casa — a API nunca quebra por causa da IA.

## 6. Operação mínima

| Tarefa | Comando |
|---|---|
| Ver logs | `docker compose logs -f app` |
| Status/saúde | `curl http://localhost:8080/api/saude` |
| Reiniciar | `docker compose restart app` |
| Atualizar código | `git pull && docker compose up -d --build` |
| Backup dos dados | `docker run --rm -v lista-casa-inteligente_casa-data:/data -v $PWD:/backup alpine cp -r /data/casa* /backup/` |
| Uso de memória | `docker stats` |
