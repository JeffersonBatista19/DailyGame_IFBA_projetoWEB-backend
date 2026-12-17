package br.edu.ifba.prg04.backend.missao.entity;

import br.edu.ifba.prg04.backend.categoria.entity.Categoria;
import br.edu.ifba.prg04.backend.infrastructure.entity.PersistenceEntity;
import br.edu.ifba.prg04.backend.usuario.entity.Usuario;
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

/**
 * Uma tarefa do usuário. Usuario 1:N Missao · Categoria 1:N Missao.
 *
 * Projeto: se "forcado" estiver vazio, o tipo (main ou side) é calculado pelo
 * sistema, olhando o prazo e o impacto. Se a pessoa escolher, "forcado" guarda a escolha.
 */
@Entity
@Table(name = "missoes")
@Getter
@Setter
@NoArgsConstructor
public class Missao extends PersistenceEntity {

    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Usuario usuario;

    @ManyToOne
    @JoinColumn(name = "categoria_id")
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private Categoria categoria;

    @Column(nullable = false)
    private String titulo;

    private LocalDate prazo;

    /** Se não fizer, o que acontece? 3 = atrapalha muito · 1 = um pouco · 0 = quase nada. */
    @Column(nullable = false)
    private int impacto = 1;

    @Enumerated(EnumType.STRING)
    private Tipo forcado;

    private LocalDate concluidaEm;

    @Enumerated(EnumType.STRING)
    private Tipo tipoConcluida;

    private int xpGanho;
}
