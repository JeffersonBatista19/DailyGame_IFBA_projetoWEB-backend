package br.edu.ifba.prg04.backend.missao.entity;

import br.edu.ifba.prg04.backend.infrastructure.entity.PersistenceEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/** Passo pequeno de uma missão. Missao 1:N Passo. */
@Entity
@Table(name = "passos")
@Getter
@Setter
@NoArgsConstructor
public class Passo extends PersistenceEntity {

    @ManyToOne(optional = false)
    @JoinColumn(name = "missao_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Missao missao;

    @Column(nullable = false)
    private String titulo;

    private boolean feito;

    public Passo(Missao missao, String titulo) {
        this.missao = missao;
        this.titulo = titulo;
    }
}
