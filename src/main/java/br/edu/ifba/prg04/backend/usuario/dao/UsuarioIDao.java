package br.edu.ifba.prg04.backend.usuario.dao;

import br.edu.ifba.prg04.backend.usuario.entity.Usuario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * DAO — UsuarioIDao (Data Access Object)
 *
 * O Spring Data JPA gera o SQL a partir do NOME do método:
 *   findByEmail → SELECT * FROM usuarios WHERE email = ?
 *
 * @author Jefferson Batista
 */
@Repository
public interface UsuarioIDao extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    // Projeto: busca do painel do admin (por nome ou e-mail), já paginada.
    Page<Usuario> findByNomeContainingIgnoreCaseOrEmailContainingIgnoreCase(String nome, String email, Pageable pageable);

    long countByStatus(String status);
}
