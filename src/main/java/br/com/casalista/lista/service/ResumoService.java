package br.com.casalista.lista.service;

import br.com.casalista.lista.dto.GrupoCorredorResponse;
import br.com.casalista.lista.dto.ItemListaResponse;
import br.com.casalista.lista.dto.ResumoListaResponse;
import br.com.casalista.lista.dto.RotinaSemanaItemResponse;
import br.com.casalista.lista.model.ItemDespensa;
import br.com.casalista.lista.model.ItemLista;
import br.com.casalista.lista.model.StatusProduto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Inteligência "sem IA externa" sobre a lista da casa (Sprint 2):
 * estimativa de total, comparação com o orçamento mensal e ordenação
 * dos itens pendentes pela ordem dos corredores do supermercado.
 *
 * <p>São regras determinísticas sobre os dados já cadastrados — zero custo de
 * API de IA e comportamento previsível, ideal para a VM de estudo.</p>
 */
@Service
public class ResumoService {

    private final ItemListaService itemListaService;
    private final ItemDespensaService itemDespensaService;
    private final CasaService casaService;

    public ResumoService(ItemListaService itemListaService, ItemDespensaService itemDespensaService,
                         CasaService casaService) {
        this.itemListaService = itemListaService;
        this.itemDespensaService = itemDespensaService;
        this.casaService = casaService;
    }

    /**
     * Soma (precoEstimado × quantidade) dos itens pendentes que têm preço,
     * conta quantos estão sem preço e compara com o orçamento da casa.
     */
    @Transactional(readOnly = true)
    public ResumoListaResponse resumir(Long casaId) {
        var casa = casaService.buscarOuFalhar(casaId);
        var pendentes = itemListaService.listarPendentes(casaId);

        BigDecimal total = BigDecimal.ZERO;
        int semPreco = 0;
        for (ItemLista item : pendentes) {
            if (item.getPrecoEstimado() == null) {
                semPreco++;
            } else {
                BigDecimal qtd = item.getQuantidade() != null ? item.getQuantidade() : BigDecimal.ONE;
                total = total.add(item.getPrecoEstimado().multiply(qtd));
            }
        }
        total = total.setScale(2, RoundingMode.HALF_UP);

        Boolean dentroDoOrcamento = casa.getOrcamentoMensal() != null
                ? total.compareTo(casa.getOrcamentoMensal()) <= 0
                : null;

        return new ResumoListaResponse(
                pendentes.size(), semPreco, total, casa.getOrcamentoMensal(), dentroDoOrcamento);
    }

    /**
     * Agrupa os pendentes por categoria ordenando os grupos pela ordem do
     * corredor (CategoriaItem.ordemCorredor) e os itens de cada grupo por nome.
     */
    @Transactional(readOnly = true)
    public List<GrupoCorredorResponse> listarOrdenadoPorCorredor(Long casaId) {
        var pendentes = itemListaService.listarPendentes(casaId);

        return pendentes.stream()
                .collect(Collectors.groupingBy(ItemLista::getCategoria))
                .entrySet().stream()
                .sorted(Comparator.comparingInt(e -> e.getKey().getOrdemCorredor()))
                .map(grupo -> new GrupoCorredorResponse(
                        grupo.getKey().name(),
                        grupo.getKey().getRotulo(),
                        grupo.getKey().getOrdemCorredor(),
                        grupo.getValue().stream()
                                .sorted(Comparator.comparing(ItemLista::getNome, String.CASE_INSENSITIVE_ORDER))
                                .map(ItemListaResponse::de)
                                .toList()))
                .toList();
    }

    /**
     * Fila semanal de checagem (Sprint 9) — o "lembrete" do servidor.
     *
     * <p>O servidor não acorda o Muse: esta lista é calculada na leitura e entregue
     * quando o Muse pergunta. Prioridade menor = mais urgente. Entram itens que
     * acabaram, vencem em ≤3 dias, estão quase acabando/abaixo do mínimo, devem
     * acabar em ≤7 dias pelo consumo estimado, ou estão sem descrição há +7 dias.</p>
     */
    @Transactional(readOnly = true)
    public List<RotinaSemanaItemResponse> listarRotinaSemanal(Long casaId) {
        var itens = itemDespensaService.listar(casaId);
        LocalDate hoje = LocalDate.now();
        LocalDateTime agora = LocalDateTime.now();

        List<RotinaSemanaItemResponse> fila = new ArrayList<>();
        for (ItemDespensa item : itens) {
            Long diasVencer = item.getValidade() != null
                    ? ChronoUnit.DAYS.between(hoje, item.getValidade()) : null;
            BigDecimal diasEstimados = estimarDiasRestantes(item);
            boolean abaixoDoMinimo = item.getQuantidade() != null && item.getQuantidadeMinima() != null
                    && item.getQuantidade().compareTo(item.getQuantidadeMinima()) <= 0;
            boolean semDescricaoRecente = item.getDescricaoAtualizadaEm() == null
                    || item.getDescricaoAtualizadaEm().isBefore(agora.minusDays(7));

            int prioridade = Integer.MAX_VALUE;
            List<String> motivos = new ArrayList<>();

            if (item.getStatusProduto() == StatusProduto.ACABOU) {
                prioridade = Math.min(prioridade, 0);
                motivos.add("marcado como acabou");
            }
            if (diasVencer != null && diasVencer <= 3) {
                prioridade = Math.min(prioridade, 1);
                motivos.add(diasVencer < 0 ? "vencido há " + (-diasVencer) + " dias"
                        : diasVencer == 0 ? "vence hoje" : "vence em " + diasVencer + " dias");
            }
            if (item.getStatusProduto() == StatusProduto.QUASE_ACABANDO
                    || item.getStatusProduto() == StatusProduto.VENCENDO || abaixoDoMinimo) {
                prioridade = Math.min(prioridade, 2);
                motivos.add(abaixoDoMinimo ? "estoque no mínimo" : "quase acabando");
            }
            if (diasEstimados != null && diasEstimados.compareTo(BigDecimal.valueOf(3)) <= 0) {
                prioridade = Math.min(prioridade, 2);
                motivos.add("deve acabar em ~" + diasEstimados.toPlainString() + " dias pelo consumo");
            }
            if ((diasVencer != null && diasVencer <= 7)
                    || (diasEstimados != null && diasEstimados.compareTo(BigDecimal.valueOf(7)) <= 0)) {
                prioridade = Math.min(prioridade, 3);
                motivos.add("revisar em breve");
            }
            if (semDescricaoRecente) {
                prioridade = Math.min(prioridade, 4);
                motivos.add(item.getDescricaoAtualizadaEm() == null
                        ? "sem descrição registrada" : "descrição há mais de 7 dias");
            }
            if (prioridade == Integer.MAX_VALUE) {
                continue;
            }

            fila.add(new RotinaSemanaItemResponse(
                    item.getId(), item.getNome(), prioridade, String.join("; ", motivos),
                    item.getQuantidade(), item.getUnidade(), item.getCategoria().name(),
                    item.getStatusProduto() != null ? item.getStatusProduto().name() : null,
                    item.getUltimaDescricao(),
                    item.getDescricaoPor() != null ? item.getDescricaoPor().getNome() : null,
                    item.getDescricaoAtualizadaEm(), item.getValidade(), diasVencer, diasEstimados));
        }

        fila.sort(Comparator.comparingInt(RotinaSemanaItemResponse::prioridade)
                .thenComparing(RotinaSemanaItemResponse::diasParaVencer,
                        Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(RotinaSemanaItemResponse::nome, String.CASE_INSENSITIVE_ORDER));
        return fila;
    }

    /** Dias estimados de estoque restante pelo consumo diário (null se não há ritmo). */
    private BigDecimal estimarDiasRestantes(ItemDespensa item) {
        if (item.getConsumoDiarioEstimado() == null || item.getConsumoDiarioEstimado().signum() <= 0
                || item.getQuantidade() == null) {
            return null;
        }
        return item.getQuantidade().divide(item.getConsumoDiarioEstimado(), 1, RoundingMode.HALF_UP);
    }
}
