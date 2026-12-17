package br.edu.ifba.prg04.backend.missao.entity;

import br.edu.ifba.prg04.backend.infrastructure.entity.PersistenceEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDate;

/** Registro de uma missão concluída. Cada uma é 1 item contra o chefe da semana. Missao 1:N Conclusao. */
@Entity
@Table(name = "conclusoes")
@Getter
@Setter
@NoArgsConstructor
public class Conclusao extends PersistenceEntity {

    @ManyToOne(optional = false)
    @JoinColumn(name = "missao_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Missao missao;

    @Column(nullable = false)
    private LocalDate data;

    private int xpGanho;

    @Enumerated(EnumType.STRING)
    private Tipo tipo;

    public Conclusao(Missao missao, LocalDate data, int xpGanho, Tipo tipo) {
        this.missao = missao;
        this.data = data;
        this.xpGanho = xpGanho;
        this.tipo = tipo;
    }
}
