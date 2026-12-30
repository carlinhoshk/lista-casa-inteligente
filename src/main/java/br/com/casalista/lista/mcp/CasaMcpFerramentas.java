package br.com.casalista.lista.mcp;

import br.com.casalista.lista.dto.AtualizarDescricaoProdutoRequest;
import br.com.casalista.lista.dto.CriarCasaRequest;
import br.com.casalista.lista.dto.CriarItemRequest;
import br.com.casalista.lista.dto.CriarMoradorRequest;
import br.com.casalista.lista.dto.ItemListaResponse;
import br.com.casalista.lista.dto.ProporItemRequest;
import br.com.casalista.lista.model.CategoriaItem;
import br.com.casalista.lista.model.FonteDescricao;
import br.com.casalista.lista.model.StatusProduto;
import br.com.casalista.lista.model.TipoRestricao;
import br.com.casalista.lista.service.AgenteNegociacaoService;
import br.com.casalista.lista.service.CasaService;
import br.com.casalista.lista.service.DespensaService;
import br.com.casalista.lista.service.ItemDespensaService;
import br.com.casalista.lista.service.ItemListaService;
import br.com.casalista.lista.service.MoradorService;
import br.com.casalista.lista.service.ResumoService;
import br.com.casalista.lista.suporte.AbrirChamadoRequest;
import br.com.casalista.lista.suporte.GravidadeChamado;
import br.com.casalista.lista.suporte.SuporteService;
import br.com.casalista.lista.suporte.TipoChamado;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springaicommunity.mcp.annotation.McpToolParam;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

/**
 * Tools MCP da casa (Sprint 5) — a superfície que um cliente MCP (Muse) enxerga.
 *
 * <p>É uma camada fina sobre os mesmos serviços da API REST: nenhuma regra de
 * negócio nova nasce aqui. Só existe com o perfil {@code mcp} ativo; o scanner de
 * anotações do Spring AI registra cada método {@code @McpTool} automaticamente.</p>
 *
 * <p>Decisões de desenho para o connector:</p>
 * <ul>
 *   <li>Retornos em texto curto e legível (pt-BR): um agente lê melhor uma linha
 *       formatada do que uma entidade; valores monetários já vêm com 2 casas;</li>
 *   <li>Tools de leitura têm "Read" no nome da descrição; tools que alteram estado
 *       avisam isso na descrição — é assim que o Muse Connector Platform classifica
 *       (Read / Write / Sensitive write) na revisão;</li>
 *   <li>{@code criar_morador} NÃO aceita o motivo privado da restrição: via MCP só se
 *       declara o tipo (rótulo público). O motivo, se houver, é cadastrado pela REST
 *       do próprio morador e nunca trafega por aqui;</li>
 *   <li>Enums chegam como texto (ex.: {@code "MERCEARIA"}) e são validados aqui,
 *       com a lista de valores válidos na mensagem de erro.</li>
 * </ul>
 */
@Service
@Profile("mcp")
public class CasaMcpFerramentas {

    private final CasaService casaService;
    private final MoradorService moradorService;
    private final ItemListaService itemListaService;
    private final ItemDespensaService itemDespensaService;
    private final ResumoService resumoService;
    private final DespensaService despensaService;
    private final AgenteNegociacaoService agenteNegociacaoService;
    private final SuporteService suporteService;

    public CasaMcpFerramentas(CasaService casaService,
                              MoradorService moradorService,
                              ItemListaService itemListaService,
                              ItemDespensaService itemDespensaService,
                              ResumoService resumoService,
                              DespensaService despensaService,
                              AgenteNegociacaoService agenteNegociacaoService,
                              SuporteService suporteService) {
        this.casaService = casaService;
        this.moradorService = moradorService;
        this.itemListaService = itemListaService;
        this.itemDespensaService = itemDespensaService;
        this.resumoService = resumoService;
        this.despensaService = despensaService;
        this.agenteNegociacaoService = agenteNegociacaoService;
        this.suporteService = suporteService;
    }

    // ------------------------------------------------------------------ casa e moradores

    @McpTool(name = "criar_casa",
            description = "Write: cria uma casa (household compartilhado) e devolve o casaId para usar nas demais tools.")
    public String criarCasa(
            @McpToolParam(description = "Nome da casa, ex.: 'Casa da Maria e do João'") String nome,
            @McpToolParam(description = "Orçamento mensal opcional em reais", required = false) BigDecimal orcamentoMensal) {
        var casa = casaService.criar(new CriarCasaRequest(nome, orcamentoMensal));
        return "Casa criada: id=%d nome=%s orcamentoMensal=%s"
                .formatted(casa.getId(), casa.getNome(), semNulo(casa.getOrcamentoMensal()));
    }

    @McpTool(name = "criar_morador",
            description = "Write: cadastra um morador na casa. tipoRestricao opcional é um rótulo público "
                    + "(GLUTEN, LACTOSE, VEGETARIANO, VEGANO, SEM_ACUCAR, OUTRA); o motivo privado não é aceito por esta tool.")
    public String criarMorador(
            @McpToolParam(description = "ID da casa") Long casaId,
            @McpToolParam(description = "Nome do morador") String nome,
            @McpToolParam(description = "Tipo de restrição (rótulo público), opcional", required = false) String tipoRestricao) {
        var restricoes = tipoRestricao == null || tipoRestricao.isBlank()
                ? List.<CriarMoradorRequest.RestricaoRequest>of()
                : List.of(new CriarMoradorRequest.RestricaoRequest(parseTipoRestricao(tipoRestricao), null));
        var morador = moradorService.criar(casaId, new CriarMoradorRequest(nome, restricoes));
        return "Morador criado: id=%d nome=%s restricoesPublicas=%s"
                .formatted(morador.getId(), morador.getNome(), morador.getRotulosPublicosDeRestricoes());
    }

    @McpTool(name = "listar_moradores",
            description = "Read: lista os moradores da casa com apenas os rótulos públicos das restrições.")
    public String listarMoradores(@McpToolParam(description = "ID da casa") Long casaId) {
        var moradores = moradorService.listarPorCasa(casaId);
        if (moradores.isEmpty()) {
            return "Nenhum morador cadastrado nesta casa.";
        }
        StringBuilder sb = new StringBuilder("Moradores:\n");
        moradores.forEach(m -> sb.append("- id=").append(m.getId())
                .append(" nome=").append(m.getNome())
                .append(" restricoesPublicas=").append(m.getRotulosPublicosDeRestricoes())
                .append("\n"));
        return sb.toString().trim();
    }

    // ------------------------------------------------------------------ lista de compras

    @McpTool(name = "get_resumo_lista",
            description = "Read: resumo da lista pendente — quantidade de itens, total estimado, "
                    + "itens sem preço e comparação com o orçamento mensal da casa.")
    public String getResumoLista(@McpToolParam(description = "ID da casa") Long casaId) {
        var r = resumoService.resumir(casaId);
        return "pendentes=%d semPreco=%d totalEstimado=%s orcamentoMensal=%s dentroDoOrcamento=%s"
                .formatted(r.totalItensPendentes(), r.itensSemPrecoEstimado(),
                        moeda(r.totalEstimado()), semNulo(r.orcamentoMensal()), String.valueOf(r.dentroDoOrcamento()));
    }

    @McpTool(name = "listar_itens_por_corredor",
            description = "Read: itens pendentes agrupados por categoria/corredor, já na ordem de compras "
                    + "(hortifrúti primeiro, limpeza por último).")
    public String listarItensPorCorredor(@McpToolParam(description = "ID da casa") Long casaId) {
        var grupos = resumoService.listarOrdenadoPorCorredor(casaId);
        if (grupos.isEmpty()) {
            return "A lista de compras está vazia (nenhum item pendente).";
        }
        StringBuilder sb = new StringBuilder("Itens pendentes por corredor:\n");
        grupos.forEach(g -> {
            sb.append("## ").append(g.rotulo()).append(" (ordem ").append(g.ordemCorredor()).append(")\n");
            g.itens().forEach(i -> sb.append("- ").append(descreverItem(i)).append("\n"));
        });
        return sb.toString().trim();
    }

    @McpTool(name = "listar_itens_pendentes",
            description = "Read: lista plana dos itens ainda não comprados, com autor de cada item quando houver.")
    public String listarItensPendentes(@McpToolParam(description = "ID da casa") Long casaId) {
        var itens = itemListaService.listarPendentes(casaId);
        if (itens.isEmpty()) {
            return "Nenhum item pendente.";
        }
        StringBuilder sb = new StringBuilder();
        itens.forEach(i -> sb.append("- ").append(descreverItem(ItemListaResponse.de(i))).append("\n"));
        return sb.toString().trim();
    }

    @McpTool(name = "adicionar_item_lista",
            description = "Write: adiciona um item à lista de compras da casa, opcionalmente assinado pelo moradorId. "
                    + "categoria é um dos valores: HORTIFRUTI, ACOUGUE_E_PEIXARIA, LATICINIOS, MERCEARIA, BEBIDAS, HIGIENE, LIMPEZA, OUTROS.")
    public String adicionarItemLista(
            @McpToolParam(description = "ID da casa") Long casaId,
            @McpToolParam(description = "ID do morador que está pedindo o item, opcional", required = false) Long moradorId,
            @McpToolParam(description = "Nome do item") String nome,
            @McpToolParam(description = "Quantidade, padrão 1", required = false) BigDecimal quantidade,
            @McpToolParam(description = "Unidade livre: un, kg, L, pacote...", required = false) String unidade,
            @McpToolParam(description = "Categoria/corredor do item", required = false) String categoria,
            @McpToolParam(description = "Preço unitário estimado em reais, opcional", required = false) BigDecimal precoEstimado) {
        var item = itemListaService.adicionar(casaId, moradorId,
                new CriarItemRequest(nome, quantidade, unidade, parseCategoria(categoria), precoEstimado, null));
        return "Item adicionado: " + descreverItem(ItemListaResponse.de(item));
    }

    @McpTool(name = "marcar_item_comprado",
            description = "Write: marca ou desmarca um item da lista como comprado (uso no mercado).")
    public String marcarItemComprado(
            @McpToolParam(description = "ID do item na lista") Long itemId,
            @McpToolParam(description = "true = comprado; false = volta para pendentes") boolean comprado) {
        var item = itemListaService.marcarComprado(itemId, comprado);
        return "Item id=%d (%s) agora está %s.".formatted(item.getId(), item.getNome(),
                comprado ? "comprado" : "pendente");
    }

    // ------------------------------------------------------------------ despensa e reposição

    @McpTool(name = "adicionar_item_despensa",
            description = "Write: lança um item no estoque da casa (despensa/geladeira). "
                    + "quantidadeMinima é o gatilho da sugestão automática de reposição.")
    public String adicionarItemDespensa(
            @McpToolParam(description = "ID da casa") Long casaId,
            @McpToolParam(description = "Nome do item") String nome,
            @McpToolParam(description = "Quantidade atual em estoque, padrão 1", required = false) BigDecimal quantidade,
            @McpToolParam(description = "Unidade livre: un, kg, L, pacote...", required = false) String unidade,
            @McpToolParam(description = "Categoria/corredor: HORTIFRUTI, ACOUGUE_E_PEIXARIA, LATICINIOS, MERCEARIA, BEBIDAS, HIGIENE, LIMPEZA, OUTROS", required = false) String categoria,
            @McpToolParam(description = "Quantidade mínima desejada, opcional", required = false) BigDecimal quantidadeMinima) {
        var item = itemDespensaService.adicionar(casaId,
                new CriarItemRequest(nome, quantidade, unidade, parseCategoria(categoria), null, quantidadeMinima));
        return "Item de despensa criado: id=%d nome=%s quantidade=%s unidade=%s minimo=%s"
                .formatted(item.getId(), item.getNome(), semNulo(item.getQuantidade()),
                        semNulo(item.getUnidade()), semNulo(item.getQuantidadeMinima()));
    }

    @McpTool(name = "listar_despensa",
            description = "Read: estoque atual da casa (despensa/geladeira).")
    public String listarDespensa(@McpToolParam(description = "ID da casa") Long casaId) {
        var itens = itemDespensaService.listar(casaId);
        if (itens.isEmpty()) {
            return "A despensa está vazia.";
        }
        StringBuilder sb = new StringBuilder("Despensa:\n");
        itens.forEach(i -> sb.append("- id=").append(i.getId())
                .append(" nome=").append(i.getNome())
                .append(" quantidade=").append(semNulo(i.getQuantidade()))
                .append(" unidade=").append(semNulo(i.getUnidade()))
                .append(" categoria=").append(i.getCategoria())
                .append(" minimo=").append(semNulo(i.getQuantidadeMinima()))
                .append("\n"));
        return sb.toString().trim();
    }

    @McpTool(name = "sugerir_reposicao",
            description = "Read: itens da despensa abaixo do mínimo que ainda não estão na lista de compras.")
    public String sugerirReposicao(@McpToolParam(description = "ID da casa") Long casaId) {
        var sugestoes = despensaService.sugerirReposicao(casaId);
        if (sugestoes.isEmpty()) {
            return "Nenhuma sugestão de reposição no momento.";
        }
        StringBuilder sb = new StringBuilder("Sugestões de reposição:\n");
        sugestoes.forEach(s -> sb.append("- itemDespensaId=").append(s.itemDespensaId())
                .append(" nome=").append(s.nome())
                .append(" atual=").append(semNulo(s.quantidadeAtual()))
                .append(" minimo=").append(semNulo(s.quantidadeMinima()))
                .append(" sugerido=").append(semNulo(s.quantidadeSugerida()))
                .append(" ").append(semNulo(s.unidade()))
                .append("\n"));
        return sb.toString().trim();
    }

    @McpTool(name = "aceitar_sugestao_reposicao",
            description = "Write: aceita uma sugestão de reposição e adiciona o item à lista de compras.")
    public String aceitarSugestaoReposicao(
            @McpToolParam(description = "ID da casa") Long casaId,
            @McpToolParam(description = "ID do item da despensa (itemDespensaId da sugestão)") Long itemDespensaId) {
        var item = despensaService.adicionarSugestao(casaId, itemDespensaId);
        return "Sugestão aceita, item adicionado à lista: " + descreverItem(item);
    }

    // ------------------------------------------------------------------ rotina semanal e Última Descrição (Sprint 9)

    @McpTool(name = "get_rotina_semana",
            description = "Read: fila semanal de checagem da casa (prioridade, motivo, última descrição). "
                    + "Use no início da revisão semanal: o servidor não acorda o agente — quem pergunta é você, quando conversar.")
    public String getRotinaSemana(@McpToolParam(description = "ID da casa") Long casaId) {
        var fila = resumoService.listarRotinaSemanal(casaId);
        if (fila.isEmpty()) {
            return "Rotina da semana limpa: nenhum item pendente de checagem.";
        }
        StringBuilder sb = new StringBuilder("Rotina da semana (prioridade, menor = mais urgente):\n");
        fila.forEach(i -> sb.append("- prioridade=").append(i.prioridade())
                .append(" itemId=").append(i.itemDespensaId())
                .append(" nome=").append(i.nome())
                .append(" motivo=\"").append(i.motivo()).append("\"")
                .append(" status=").append(semNulo(i.statusProduto()))
                .append(" ultimaDescricao=\"").append(semNulo(i.ultimaDescricao())).append("\"")
                .append(" diasEstimados=").append(semNulo(i.diasEstimadosRestantes()))
                .append("\n"));
        return sb.toString().trim();
    }

    @McpTool(name = "registrar_descricao_produto",
            description = "Write: salva a Última Descrição do Produto (texto + status CHEIO/METADE/QUASE_ACABANDO/ACABOU/VENCENDO) "
                    + "e a fonte (FALA_USUARIO, FOTO_GELADEIRA, FOTO_ARMARIO, NOTA_FISCAL, INFERENCIA_MUSE). Não apague estoque sem confirmação do morador.")
    public String registrarDescricaoProduto(
            @McpToolParam(description = "ID da casa") Long casaId,
            @McpToolParam(description = "ID do item na despensa") Long itemId,
            @McpToolParam(description = "ID do morador em nome de quem registra, opcional", required = false) Long moradorId,
            @McpToolParam(description = "Descrição curta, ex.: 'metade do pacote, no armário alto'") String texto,
            @McpToolParam(description = "CHEIO, METADE, QUASE_ACABANDO, ACABOU ou VENCENDO, opcional", required = false) String status,
            @McpToolParam(description = "FALA_USUARIO, FOTO_GELADEIRA, FOTO_ARMARIO, NOTA_FISCAL ou INFERENCIA_MUSE, opcional", required = false) String fonte,
            @McpToolParam(description = "Quantidade atual percebida, opcional", required = false) BigDecimal quantidadeAtual,
            @McpToolParam(description = "Consumo diário estimado (na unidade do item), opcional", required = false) BigDecimal consumoDiarioEstimado,
            @McpToolParam(description = "Validade ISO yyyy-MM-dd, opcional", required = false) String validade) {
        var item = itemDespensaService.atualizarDescricao(casaId, itemId, new AtualizarDescricaoProdutoRequest(
                moradorId, texto, parseStatusProduto(status), parseFonte(fonte),
                quantidadeAtual, consumoDiarioEstimado, parseData(validade)));
        return "Descricao registrada: id=%d nome=%s status=%s descricao=\"%s\" por=%s fonte=%s"
                .formatted(item.getId(), item.getNome(), semNulo(item.getStatusProduto()),
                        semNulo(item.getUltimaDescricao()),
                        item.getDescricaoPor() != null ? item.getDescricaoPor().getNome() : null,
                        semNulo(item.getDescricaoFonte()));
    }

    // ------------------------------------------------------------------ negociação entre agentes

    @McpTool(name = "propor_item_negociado",
            description = "Write: um morador propõe um item à lista comum. Os agentes dos outros moradores "
                    + "avaliam as restrições deles; havendo incompatibilidade, o item NÃO entra e a resposta "
                    + "traz só o rótulo público da restrição + uma alternativa sugerida (nunca o motivo privado).")
    public String proporItemNegociado(
            @McpToolParam(description = "ID da casa") Long casaId,
            @McpToolParam(description = "ID do morador que propõe o item") Long moradorId,
            @McpToolParam(description = "Nome do item proposto") String nome,
            @McpToolParam(description = "Quantidade, padrão 1", required = false) BigDecimal quantidade,
            @McpToolParam(description = "Unidade livre: un, kg, L, pacote...", required = false) String unidade,
            @McpToolParam(description = "Categoria/corredor: HORTIFRUTI, ACOUGUE_E_PEIXARIA, LATICINIOS, MERCEARIA, BEBIDAS, HIGIENE, LIMPEZA, OUTROS", required = false) String categoria,
            @McpToolParam(description = "Preço unitário estimado em reais, opcional", required = false) BigDecimal precoEstimado) {
        var resultado = agenteNegociacaoService.proporItem(casaId, new ProporItemRequest(
                moradorId, nome, quantidade, unidade, parseCategoria(categoria), precoEstimado));

        if (resultado.aceito()) {
            return "ACEITO: " + resultado.mensagem() + " Item: " + descreverItem(resultado.itemAdicionado());
        }
        StringBuilder sb = new StringBuilder("BARRADO: ").append(resultado.mensagem()).append("\nConflitos:\n");
        resultado.conflitos().forEach(c -> sb.append("- morador=").append(c.morador())
                .append(" restricaoPublica=\"").append(c.restricaoPublica()).append("\"")
                .append(" mensagem=\"").append(c.mensagem()).append("\"")
                .append(" alternativaSugerida=\"").append(c.alternativaSugerida()).append("\"\n"));
        return sb.toString().trim();
    }

    // ------------------------------------------------------------------ suporte

    @McpTool(name = "abrir_chamado_suporte",
            description = "Write: registra um chamado de suporte (reclamação, bug, sugestão ou dúvida sobre a lista da casa) "
                    + "como issue no GitHub, marcada como criada pelo Muse. Só chame DEPOIS de mostrar o resumo ao morador "
                    + "e ele confirmar; não inclua dados privados (como motivo de restrição alimentar).")
    public String abrirChamadoSuporte(
            @McpToolParam(description = "ID da casa") Long casaId,
            @McpToolParam(description = "ID do morador que está reclamando") Long moradorId,
            @McpToolParam(description = "BUG, SUGESTAO ou DUVIDA") String tipo,
            @McpToolParam(description = "Resumo curto do que aconteceu, até 1000 caracteres") String relato,
            @McpToolParam(description = "BAIXA, MEDIA ou ALTA; padrão MEDIA", required = false) String gravidade,
            @McpToolParam(description = "Item, rota ou ação envolvida, opcional", required = false) String contexto,
            @McpToolParam(description = "true somente se o morador confirmou o envio") boolean confirmadoPeloMorador) {
        var resposta = suporteService.abrir(casaId, new AbrirChamadoRequest(moradorId,
                parseEnum(TipoChamado.class, tipo, "tipo"),
                gravidade == null || gravidade.isBlank() ? null : parseEnum(GravidadeChamado.class, gravidade, "gravidade"),
                relato, contexto, confirmadoPeloMorador));
        return "%s Link: %s".formatted(resposta.mensagem(), resposta.url());
    }

    private static <E extends Enum<E>> E parseEnum(Class<E> tipo, String valor, String campo) {
        try {
            return Enum.valueOf(tipo, valor.trim().toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("%s invalido: '%s'. Valores: %s"
                    .formatted(campo, valor, Arrays.toString(tipo.getEnumConstants())));
        }
    }

    // ------------------------------------------------------------------ helpers de formatação/validação

    /** Linha única e legível de um item da lista (formato pensado para o agente). */
    private String descreverItem(ItemListaResponse item) {
        return "id=%d nome=%s quantidade=%s unidade=%s categoria=%s precoEstimado=%s comprado=%s pedidoPor=%s"
                .formatted(item.id(), item.nome(), semNulo(item.quantidade()), semNulo(item.unidade()),
                        semNulo(item.categoria()), semNulo(item.precoEstimado()),
                        item.comprado(), semNulo(item.adicionadoPor()));
    }

    private CategoriaItem parseCategoria(String texto) {
        if (texto == null || texto.isBlank()) {
            return null; // o service aplica o padrão OUTROS
        }
        try {
            return CategoriaItem.valueOf(texto.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Categoria invalida: '" + texto + "'. Valores validos: " + valores(CategoriaItem.class));
        }
    }

    private StatusProduto parseStatusProduto(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            return StatusProduto.valueOf(texto.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Status invalido: '" + texto + "'. Valores validos: " + valores(StatusProduto.class));
        }
    }

    private FonteDescricao parseFonte(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            return FonteDescricao.valueOf(texto.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Fonte invalida: '" + texto + "'. Valores validos: " + valores(FonteDescricao.class));
        }
    }

    private LocalDate parseData(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(texto.trim());
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Data invalida: '" + texto + "'. Use o formato yyyy-MM-dd.");
        }
    }

    private TipoRestricao parseTipoRestricao(String texto) {
        try {
            return TipoRestricao.valueOf(texto.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Tipo de restricao invalido: '" + texto + "'. Valores validos: " + valores(TipoRestricao.class));
        }
    }

    /** Lista de nomes de um enum, para montar mensagens de erro legíveis ao agente. */
    private static <E extends Enum<E>> String valores(Class<E> tipo) {
        return Arrays.toString(tipo.getEnumConstants());
    }

    private String moeda(BigDecimal valor) {
        return valor == null ? "null" : valor.setScale(2).toPlainString();
    }

    private String semNulo(Object valor) {
        return valor == null ? "null" : valor.toString();
    }
}
