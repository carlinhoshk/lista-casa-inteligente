package br.com.casalista.lista.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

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

    /**
     * "Última Descrição do Produto" (Sprint 9): o que o Muse dos moradores registrou
     * por último sobre este item — texto livre + estado estruturado + autoria/fonte.
     * É a memória compartilhada da casa: qualquer Muse dos 3 pode ler e atualizar.
     */
    private String ultimaDescricao;

    @Enumerated(EnumType.STRING)
    private StatusProduto statusProduto;

    private LocalDateTime descricaoAtualizadaEm;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "descricao_por_id")
    private Morador descricaoPor;

    @Enumerated(EnumType.STRING)
    private FonteDescricao descricaoFonte;

    /**
     * Ritmo de consumo informado/observado (na unidade do item), usado para estimar
     * quantos dias o estoque atual dura. Nulo = sem previsão automática.
     */
    private BigDecimal consumoDiarioEstimado;

    /** Dia da última compra conhecida (importação de nota ou cadastro manual com data). */
    private LocalDate dataUltimaCompra;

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

    public String getUltimaDescricao() {
        return ultimaDescricao;
    }

    public void setUltimaDescricao(String ultimaDescricao) {
        this.ultimaDescricao = ultimaDescricao;
    }

    public StatusProduto getStatusProduto() {
        return statusProduto;
    }

    public void setStatusProduto(StatusProduto statusProduto) {
        this.statusProduto = statusProduto;
    }

    public LocalDateTime getDescricaoAtualizadaEm() {
        return descricaoAtualizadaEm;
    }

    public void setDescricaoAtualizadaEm(LocalDateTime descricaoAtualizadaEm) {
        this.descricaoAtualizadaEm = descricaoAtualizadaEm;
    }

    public Morador getDescricaoPor() {
        return descricaoPor;
    }

    public void setDescricaoPor(Morador descricaoPor) {
        this.descricaoPor = descricaoPor;
    }

    public FonteDescricao getDescricaoFonte() {
        return descricaoFonte;
    }

    public void setDescricaoFonte(FonteDescricao descricaoFonte) {
        this.descricaoFonte = descricaoFonte;
    }

    public BigDecimal getConsumoDiarioEstimado() {
        return consumoDiarioEstimado;
    }

    public void setConsumoDiarioEstimado(BigDecimal consumoDiarioEstimado) {
        this.consumoDiarioEstimado = consumoDiarioEstimado;
    }

    public LocalDate getDataUltimaCompra() {
        return dataUltimaCompra;
    }

    public void setDataUltimaCompra(LocalDate dataUltimaCompra) {
        this.dataUltimaCompra = dataUltimaCompra;
    }

    public Casa getCasa() {
        return casa;
    }

    public void setCasa(Casa casa) {
        this.casa = casa;
    }
}
