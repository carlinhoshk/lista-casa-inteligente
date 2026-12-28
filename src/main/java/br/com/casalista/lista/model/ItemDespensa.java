package br.com.casalista.lista.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Item atualmente estocado em casa (despensa/geladeira).
 *
 * <p>A {@code quantidadeMinima} é o gatilho da sugestão de reposição (Sprint 2):
 * quando o estoque fica abaixo dela, o item é proposto para a lista automaticamente.</p>
 */
@Entity
@Table(name = "itens_despensa")
public class ItemDespensa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    private BigDecimal quantidade;

    private String unidade;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CategoriaItem categoria = CategoriaItem.OUTROS;

    /** Abaixo desta quantidade, considera-se que precisa repor. */
    private BigDecimal quantidadeMinima;

    /** Validade opcional (controle de vencimento em versão futura). */
    private LocalDate validade;

    /**
     * Código do produto na loja emissora (vem da consulta resumida da NFC-e — Foto 1).
     * Serve para casar o mesmo produto em notas futuras do mesmo mercado, sem depender do nome abreviado.
     */
    private String codigoExterno;

    /** Último preço unitário visto numa nota importada (não é histórico completo — só o mais recente). */
    private BigDecimal ultimoPrecoUnitario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "casa_id", nullable = false)
    private Casa casa;

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public BigDecimal getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(BigDecimal quantidade) {
        this.quantidade = quantidade;
    }

    public String getUnidade() {
        return unidade;
    }

    public void setUnidade(String unidade) {
        this.unidade = unidade;
    }

    public CategoriaItem getCategoria() {
        return categoria;
    }

    public void setCategoria(CategoriaItem categoria) {
        this.categoria = categoria;
    }

    public BigDecimal getQuantidadeMinima() {
        return quantidadeMinima;
    }

    public void setQuantidadeMinima(BigDecimal quantidadeMinima) {
        this.quantidadeMinima = quantidadeMinima;
    }

    public LocalDate getValidade() {
        return validade;
    }

    public void setValidade(LocalDate validade) {
        this.validade = validade;
    }

    public String getCodigoExterno() {
        return codigoExterno;
    }

    public void setCodigoExterno(String codigoExterno) {
        this.codigoExterno = codigoExterno;
    }

    public BigDecimal getUltimoPrecoUnitario() {
        return ultimoPrecoUnitario;
    }

    public void setUltimoPrecoUnitario(BigDecimal ultimoPrecoUnitario) {
        this.ultimoPrecoUnitario = ultimoPrecoUnitario;
    }

    public Casa getCasa() {
        return casa;
    }

    public void setCasa(Casa casa) {
        this.casa = casa;
    }
}
