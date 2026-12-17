package br.edu.ifba.prg04.backend.usuario.service;

import br.edu.ifba.prg04.backend.usuario.entity.Usuario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * SERVICE (contrato) — UsuarioIService
 *
 * Interface que define O QUE a camada de serviço de usuários oferece.
 * O Controller depende desta interface (e não da classe concreta),
 * seguindo o padrão do projeto exemplo do professor.
 *
 * @author Jefferson Batista
 */
public interface UsuarioIService {

    // Projeto: o findAll ganhou um filtro de busca (nome ou e-mail) para o painel do admin.
    Page<Usuario> findAll(String busca, Pageable pageable);

    Usuario findById(Long id);

    Usuario save(Usuario usuario);

    Usuario update(Usuario usuario);

    void delete(Long id);
}
