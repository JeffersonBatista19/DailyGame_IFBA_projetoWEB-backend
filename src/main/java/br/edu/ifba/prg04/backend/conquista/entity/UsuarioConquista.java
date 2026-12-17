package br.edu.ifba.prg04.backend.conquista.entity;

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

/** Liga o usuário à conquista que ele desbloqueou. Usuario N:N Conquista. */
@Entity
@Table(name = "usuarios_conquistas", uniqueConstraints = @UniqueConstraint(columnNames = {"usuario_id", "conquista_id"}))
@Getter
@Setter
@NoArgsConstructor
public class UsuarioConquista extends PersistenceEntity {

    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Usuario usuario;

    @ManyToOne(optional = false)
    @JoinColumn(name = "conquista_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Conquista conquista;

    @Column(nullable = false)
    private LocalDate data;

    public UsuarioConquista(Usuario usuario, Conquista conquista, LocalDate data) {
        this.usuario = usuario;
        this.conquista = conquista;
        this.data = data;
    }
}
