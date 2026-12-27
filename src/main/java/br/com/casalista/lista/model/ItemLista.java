package br.com.casalista.lista.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * Item da lista de compras compartilhada da casa.
 *
 * <p>{@code adicionadoPor} guarda quem pediu o item — útil para a negociação da
 * Sprint 2 saber de quem é a preferência sem precisar expor o motivo dela.</p>
 */
@Entity
@Table(name = "itens_lista")
public class ItemLista {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    /** Quantidade pedida (ex.: 2). {@code null} no cadastro vira 1 no serviço. */
    private BigDecimal quantidade;

    /** Unidade de medida livre: "un", "kg", "L", "pacote"... */
    private String unidade;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CategoriaItem categoria = CategoriaItem.OUTROS;

    /** Preço unitário estimado informado pelo morador; alimenta a estimativa de total. */
    private BigDecimal precoEstimado;

    /** true depois que alguém marca o item como comprado no mercado. */
    private boolean comprado = false;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "casa_id", nullable = false)
    private Casa casa;

    /** Quem adicionou (pode ser nulo em itens vindos de sugestões automáticas). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "adicionado_por_id")
    private Morador adicionadoPor;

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

    public BigDecimal getPrecoEstimado() {
        return precoEstimado;
    }

    public void setPrecoEstimado(BigDecimal precoEstimado) {
        this.precoEstimado = precoEstimado;
    }

    public boolean isComprado() {
        return comprado;
    }

    public void setComprado(boolean comprado) {
        this.comprado = comprado;
    }

    public Casa getCasa() {
        return casa;
    }

    public void setCasa(Casa casa) {
        this.casa = casa;
    }

    public Morador getAdicionadoPor() {
        return adicionadoPor;
    }

    public void setAdicionadoPor(Morador adicionadoPor) {
        this.adicionadoPor = adicionadoPor;
    }
}
