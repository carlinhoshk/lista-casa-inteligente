package br.com.casalista.lista.service;

import br.com.casalista.lista.dto.GrupoCorredorResponse;
import br.com.casalista.lista.dto.ItemListaResponse;
import br.com.casalista.lista.dto.ResumoListaResponse;
import br.com.casalista.lista.model.ItemLista;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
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
    private final CasaService casaService;

    public ResumoService(ItemListaService itemListaService, CasaService casaService) {
        this.itemListaService = itemListaService;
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
}
