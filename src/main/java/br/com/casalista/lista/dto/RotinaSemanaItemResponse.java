package br.com.casalista.lista.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Um item da fila semanal de checagem (o "lembrete" do servidor).
 *
 * <p>O servidor não acorda o Muse: esta fila é calculada na leitura e entregue
 * quando o Muse consulta — prioridade menor é mais urgente (0 = acabou primeiro).
 * {@code motivo} explica em linguagem simples por que o item entrou na fila.</p>
 */
public record RotinaSemanaItemResponse(
        Long itemDespensaId,
        String nome,
        int prioridade,
        String motivo,
        BigDecimal quantidade,
        String unidade,
        String categoria,
        String statusProduto,
        String ultimaDescricao,
        String descricaoPor,
        LocalDateTime descricaoAtualizadaEm,
        LocalDate validade,
        Long diasParaVencer,
        BigDecimal diasEstimadosRestantes
) {
}
