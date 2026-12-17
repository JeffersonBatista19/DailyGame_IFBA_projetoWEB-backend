package br.edu.ifba.prg04.backend.personagem.entity;

import br.edu.ifba.prg04.backend.infrastructure.entity.PersistenceEntity;
import br.edu.ifba.prg04.backend.usuario.entity.Usuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDate;

/** O alter ego do usuário: nome, foto, XP e moedas. (Usuario 1:1 Personagem) */
// Projeto: o nível não é guardado, é calculado a partir do XP (100 XP por nível).
@Entity
@Table(name = "personagens")
@Getter
@Setter
@NoArgsConstructor
public class Personagem extends PersistenceEntity {

    @OneToOne(optional = false)
    @JoinColumn(name = "usuario_id", nullable = false, unique = true)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Usuario usuario;

    @Column(nullable = false)
    private String nome;

    /** Foto do personagem (imagem em texto, data URL). */
    // Projeto: TEXT funciona no H2 e no PostgreSQL (o @Lob de String vira "oid" no PostgreSQL e dá erro ao ler)
    @Column(columnDefinition = "TEXT")
    private String foto;

    /** Imagem de fundo que a própria pessoa enviou. */
    @Column(columnDefinition = "TEXT")
    private String fundo;

    private int xp;

    private int moedas;

    @Column(nullable = false)
    private LocalDate criadoEm = LocalDate.now();

    public int getNivel() {
        return xp / 100 + 1;
    }
}
