package br.edu.ifba.prg04.backend.chefe.entity;

import br.edu.ifba.prg04.backend.infrastructure.entity.PersistenceEntity;
import br.edu.ifba.prg04.backend.usuario.entity.Usuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDate;

/**
 * O chefe da semana. Usuario 1:N Chefe (um por semana).
 * "resultado" fica vazio até a pessoa enfrentar; depois guarda a % de dano causado.
 */
@Entity
@Table(name = "chefes", uniqueConstraints = @UniqueConstraint(columnNames = {"usuario_id", "semana"}))
@Getter
@Setter
@NoArgsConstructor
public class Chefe extends PersistenceEntity {

    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Usuario usuario;

    @Column(nullable = false)
    private String nome;

    /** Segunda-feira da semana do chefe. */
    @Column(nullable = false)
    private LocalDate semana;

    @Column(nullable = false)
    private int meta = 5;

    private Integer resultado;
}
