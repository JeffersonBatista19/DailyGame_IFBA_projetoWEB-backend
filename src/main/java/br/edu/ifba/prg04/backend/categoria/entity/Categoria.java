package br.edu.ifba.prg04.backend.categoria.entity;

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

/** Categoria das missões (estudo, trabalho...). Usuario 1:N Categoria. */
@Entity
@Table(name = "categorias")
@Getter
@Setter
@NoArgsConstructor
public class Categoria extends PersistenceEntity {

    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Usuario usuario;

    @Column(nullable = false)
    private String nome;

    public Categoria(Usuario usuario, String nome) {
        this.usuario = usuario;
        this.nome = nome;
    }
}
