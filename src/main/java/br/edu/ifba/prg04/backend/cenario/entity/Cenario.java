package br.edu.ifba.prg04.backend.cenario.entity;

import br.edu.ifba.prg04.backend.infrastructure.entity.PersistenceEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Cenário de fundo do site. Quem gerencia é o admin.
 * "arquivo" é o endereço da imagem (ex.: "/cenarios/dunas.jpg", da pasta public do React, ou um link).
 */
// Projeto: classe de conteúdo gerenciado pelo admin.
@Entity
@Table(name = "cenarios")
@Getter
@Setter
@NoArgsConstructor
public class Cenario extends PersistenceEntity {

    @Column(nullable = false)
    private String nome;

    // Projeto: TEXT em vez de @Lob, para funcionar também no PostgreSQL (Supabase)
    @Column(nullable = false, columnDefinition = "TEXT")
    private String arquivo;

    /** Crédito do autor da imagem (para respeitar a licença). */
    private String credito;

    @Column(nullable = false)
    private boolean ativa = true;
}
