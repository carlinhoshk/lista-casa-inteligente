package br.com.casalista.lista.model;

import jakarta.persistence.*;

/**
 * Restrição de um morador.
 *
 * <p>Dois campos com naturezas opostas de propósito:</p>
 * <ul>
 *   <li>{@code tipo} → gera o rótulo público, compartilhável com o outro agente;</li>
 *   <li>{@code motivoPrivado} → detalhe pessoal (ex.: condição de saúde). Fica só no
 *       banco e no contexto local do morador; nenhuma DTO pública o expõe.</li>
 * </ul>
 */
@Entity
@Table(name = "restricoes")
public class Restricao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoRestricao tipo;

    /** Motivo detalhado e PRIVADO. Nunca incluir em respostas de negociação entre agentes. */
    private String motivoPrivado;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "morador_id", nullable = false)
    private Morador morador;

    public Long getId() {
        return id;
    }

    public TipoRestricao getTipo() {
        return tipo;
    }

    public void setTipo(TipoRestricao tipo) {
        this.tipo = tipo;
    }

    public String getMotivoPrivado() {
        return motivoPrivado;
    }

    public void setMotivoPrivado(String motivoPrivado) {
        this.motivoPrivado = motivoPrivado;
    }

    public Morador getMorador() {
        return morador;
    }

    public void setMorador(Morador morador) {
        this.morador = morador;
    }
}
