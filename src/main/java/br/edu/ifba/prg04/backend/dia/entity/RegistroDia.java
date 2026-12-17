package br.edu.ifba.prg04.backend.dia.entity;

import br.edu.ifba.prg04.backend.infrastructure.entity.PersistenceEntity;
import br.edu.ifba.prg04.backend.usuario.entity.Usuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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

/** Modo escolhido em um dia e os descansos feitos. Usuario 1:N RegistroDia. */
@Entity
@Table(name = "registros_dia", uniqueConstraints = @UniqueConstraint(columnNames = {"usuario_id", "data"}))
@Getter
@Setter
@NoArgsConstructor
public class RegistroDia extends PersistenceEntity {

    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Usuario usuario;

    @Column(nullable = false)
    private LocalDate data;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Modo modo;

    /** Descansos do dia separados por vírgula (dormir, agua, pausa). */
    @Column(nullable = false)
    private String descansos = "";
}
