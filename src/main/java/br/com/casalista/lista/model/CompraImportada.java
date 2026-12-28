package br.com.casalista.lista.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Registro de uma NFC-e já importada (Foto 1: rodapé com chave + QR).
 *
 * <p>A chave de 44 dígitos é a identidade da nota: a constraint única
 * (casa + chave) impede importar a mesma compra duas vezes — e duplicar estoque.</p>
 */
@Entity
@Table(name = "compras_importadas", uniqueConstraints =
        @UniqueConstraint(name = "uk_compra_casa_chave", columnNames = {"casa_id", "chave"}))
public class CompraImportada {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 44)
    private String chave;

    private String emitente;

    private Integer totalItens;

    private BigDecimal valorTotal;

    private BigDecimal desconto;

    private BigDecimal valorPago;

    private LocalDateTime importadaEm;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "casa_id", nullable = false)
    private Casa casa;

    @PrePersist
    void aoImportar() {
        this.importadaEm = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getChave() {
        return chave;
    }

    public void setChave(String chave) {
        this.chave = chave;
    }

    public String getEmitente() {
        return emitente;
    }

    public void setEmitente(String emitente) {
        this.emitente = emitente;
    }

    public Integer getTotalItens() {
        return totalItens;
    }

    public void setTotalItens(Integer totalItens) {
        this.totalItens = totalItens;
    }

    public BigDecimal getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(BigDecimal valorTotal) {
        this.valorTotal = valorTotal;
    }

    public BigDecimal getDesconto() {
        return desconto;
    }

    public void setDesconto(BigDecimal desconto) {
        this.desconto = desconto;
    }

    public BigDecimal getValorPago() {
        return valorPago;
    }

    public void setValorPago(BigDecimal valorPago) {
        this.valorPago = valorPago;
    }

    public LocalDateTime getImportadaEm() {
        return importadaEm;
    }

    public Casa getCasa() {
        return casa;
    }

    public void setCasa(Casa casa) {
        this.casa = casa;
    }
}
