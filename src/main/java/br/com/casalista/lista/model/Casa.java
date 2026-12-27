package br.com.casalista.lista.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Uma casa/household é a unidade de compartilhamento do app:
 * moradores, lista de compras e despensa pertencem a ela.
 *
 * <p>Na Muse Network real, cada morador teria seu próprio agente; aqui, a "casa"
 * representa a conexão compartilhada entre os agentes dos moradores.</p>
 */
@Entity
@Table(name = "casas")
public class Casa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Nome amigável, ex.: "Casa da Maria e do João". */
    @Column(nullable = false)
    private String nome;

    /** Orçamento mensal opcional para compras; usado na estimativa da Sprint 2. */
    private BigDecimal orcamentoMensal;

    private LocalDateTime criadaEm;

    @PrePersist
    void aoCriar() {
        this.criadaEm = LocalDateTime.now();
    }

    // --- getters/setters (JPA exige construtor padrão; estrutura simples de estudo) ---

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public BigDecimal getOrcamentoMensal() {
        return orcamentoMensal;
    }

    public void setOrcamentoMensal(BigDecimal orcamentoMensal) {
        this.orcamentoMensal = orcamentoMensal;
    }

    public LocalDateTime getCriadaEm() {
        return criadaEm;
    }
}
