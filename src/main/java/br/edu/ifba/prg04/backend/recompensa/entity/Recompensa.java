package br.edu.ifba.prg04.backend.recompensa.entity;

import br.edu.ifba.prg04.backend.infrastructure.entity.PersistenceEntity;
import br.edu.ifba.prg04.backend.usuario.entity.Usuario;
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

/** Prêmio que a própria pessoa cria e troca por moedas. Usuario 1:N Recompensa. */
@Entity
@Table(name = "recompensas")
@Getter
@Setter
@NoArgsConstructor
public class Recompensa extends PersistenceEntity {

    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Usuario usuario;

    @Column(nullable = false)
    private String titulo;

    @Column(nullable = false)
    private int preco;
}
