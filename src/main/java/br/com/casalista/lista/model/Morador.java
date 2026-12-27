package br.com.casalista.lista.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Morador de uma casa. Cada morador corresponde, no modelo de estudo, ao "dono"
 * de um agente pessoal: suas restrições são avaliadas localmente antes de qualquer
 * item ser proposto ao outro agente.
 */
@Entity
@Table(name = "moradores")
public class Morador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "casa_id", nullable = false)
    private Casa casa;

    /** Restrições alimentares/preferências; cascade para salvar tudo junto ao criar o morador. */
    @OneToMany(mappedBy = "morador", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<Restricao> restricoes = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public Casa getCasa() {
        return casa;
    }

    public void setCasa(Casa casa) {
        this.casa = casa;
    }

    public List<Restricao> getRestricoes() {
        return restricoes;
    }

    /** Rótulos públicos das restrições (sem jamais expor o motivo privado). */
    public List<String> getRotulosPublicosDeRestricoes() {
        return restricoes.stream()
                .map(r -> r.getTipo().getRotuloPublico())
                .toList();
    }
}
