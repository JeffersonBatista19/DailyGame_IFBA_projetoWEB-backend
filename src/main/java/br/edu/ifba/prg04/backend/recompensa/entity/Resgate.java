package br.edu.ifba.prg04.backend.recompensa.entity;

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

import java.time.LocalDate;

/** Cada vez que a pessoa troca moedas por uma recompensa. Recompensa 1:N Resgate. */
@Entity
@Table(name = "resgates")
@Getter
@Setter
@NoArgsConstructor
public class Resgate extends PersistenceEntity {

    @ManyToOne(optional = false)
    @JoinColumn(name = "recompensa_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Recompensa recompensa;

    @Column(nullable = false)
    private LocalDate data;

    public Resgate(Recompensa recompensa, LocalDate data) {
        this.recompensa = recompensa;
        this.data = data;
    }
}
