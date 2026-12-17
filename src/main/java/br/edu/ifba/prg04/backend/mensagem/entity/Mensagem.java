package br.edu.ifba.prg04.backend.mensagem.entity;

import br.edu.ifba.prg04.backend.infrastructure.entity.PersistenceEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Frase de motivação. Quem gerencia é o admin.
 * O texto pode ter {n} (missões concluídas), {categoria}, {nivel} e {chefe}, que são trocados na hora.
 */
@Entity
@Table(name = "mensagens")
@Getter
@Setter
@NoArgsConstructor
public class Mensagem extends PersistenceEntity {

    @Column(nullable = false, length = 300)
    private String texto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Gatilho gatilho;

    @Column(nullable = false)
    private boolean ativa = true;
}
