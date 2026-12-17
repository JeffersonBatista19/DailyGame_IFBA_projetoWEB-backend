package br.edu.ifba.prg04.backend.conquista.entity;

import br.edu.ifba.prg04.backend.infrastructure.entity.PersistenceEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Conquista que o usuário pode desbloquear. Quem gerencia é o admin.
 * "regra" tem o formato METRICA:valor, por exemplo MISSOES:5 (concluir 5 missões).
 * Métricas: MISSOES, NIVEL, DESCANSOS, RESGATES, CHEFES.
 */
@Entity
@Table(name = "conquistas")
@Getter
@Setter
@NoArgsConstructor
public class Conquista extends PersistenceEntity {

    @Column(nullable = false)
    private String titulo;

    @Column(nullable = false)
    private String descricao;

    @Column(nullable = false)
    private String regra;
}
