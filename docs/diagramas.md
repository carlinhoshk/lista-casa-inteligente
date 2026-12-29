# Diagramas do ecossistema ListaCasa

Versão canônica dos diagramas. O `README.md` mostra só o system design;
os fluxos detalhados moram aqui.

## 1. System design — REST (Balcão) e MCP (Sino)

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

## 2. Rotina semanal — o Muse puxa, o servidor nao acorda ninguem

```mermaid
sequenceDiagram
    participant U as Morador
    participant M as Muse
    participant B as Balcao REST
    U->>M: Rotina da casa
    M->>B: GET rotina-semana
    B-->>M: fila priorizada
    M->>U: Cafe cheio, metade ou quase acabando?
    U-->>M: Metade
    M->>B: PATCH descricao status METADE
    B-->>M: ficha atualizada
    M->>U: Confirma e salva
```

## 3. Nota fiscal pelo rodape — sem OCR

```mermaid
sequenceDiagram
    participant U as Morador
    participant M as Muse
    participant B as Balcao REST
    participant S as SEFAZ-SP
    U->>M: Foto do rodape ou link do QR
    M->>B: POST validar-chave
    M->>B: POST importar-url
    B->>S: GET consulta resumida oficial
    S-->>B: itens e precos da nota
    B-->>M: criados e atualizados
```

## 4. Foto de geladeira ou armario

```mermaid
flowchart LR
    U["Morador fotografa"] --> M["Muse compara com a despensa"]
    M --> C{"Morador confirma?"}
    C -->|sim| B["Atualiza ficha e estoque"]
    C -->|nao| X["Nada e salvo"]
```

## 5. Modelo de dados (simplificado)

```mermaid
flowchart TB
    CASA["Casa"] --> MORADOR["Morador"]
    MORADOR --> RESTRICAO["Restricao<br/>rotulo publico"]
    CASA --> LISTA["ItemLista"]
    CASA --> DESPENSA["ItemDespensa<br/>Ultima Descricao + status"]
    CASA --> COMPRA["CompraImportada<br/>chave UK anti-duplicidade"]
```
