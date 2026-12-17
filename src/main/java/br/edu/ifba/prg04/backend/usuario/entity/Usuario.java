package br.edu.ifba.prg04.backend.usuario.entity;

import br.edu.ifba.prg04.backend.cenario.entity.Cenario;
import br.edu.ifba.prg04.backend.infrastructure.entity.PersistenceEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.io.Serial;
import java.io.Serializable;

/**
 * ENTITY — Usuario
 *
 * Representa a tabela "usuarios" no banco de dados.
 * Herda o campo {@code id} de {@link PersistenceEntity}.
 *
 * A entidade não sai direto na API: o controller recebe e devolve DTOs
 * (pacote usuario.dto) e o ObjectMapperUtil faz a conversão.
 *
 * @author Jefferson Batista
 */
@Entity
@Table(name = "usuarios")
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class Usuario extends PersistenceEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Column(name = "nome", nullable = false)
    private String nome;

    @Column(name = "email", nullable = false, unique = true)
    private String email;

    // A senha é guardada criptografada (BCrypt) e nunca sai pela API.
    @Column(name = "senha", nullable = false)
    private String senha;

    /** Status do usuário: "Ativo", "Inativo" ou "Pendente". */
    // Projeto: tirei o valor padrão daqui, porque ele "reativava" o usuário toda vez
    // que o PUT vinha sem status. O padrão "Ativo" agora é aplicado no service.
    @Column(name = "status", nullable = false)
    private String status;

    // Projeto: papel do usuário (USER ou ADMIN). Também é definido no service.
    @Enumerated(EnumType.STRING)
    @Column(name = "papel", nullable = false)
    private Papel papel;

    // Projeto: cenário de fundo escolhido (N usuários para 1 cenário).
    // Se o admin apagar o cenário, o usuário fica sem fundo (SET NULL).
    @ManyToOne
    @JoinColumn(name = "cenario_id")
    @OnDelete(action = OnDeleteAction.SET_NULL)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Cenario cenario;
}
