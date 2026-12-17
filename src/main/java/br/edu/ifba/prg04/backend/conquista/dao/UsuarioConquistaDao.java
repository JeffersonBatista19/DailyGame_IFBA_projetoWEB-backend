package br.edu.ifba.prg04.backend.conquista.dao;

import br.edu.ifba.prg04.backend.conquista.entity.UsuarioConquista;
import br.edu.ifba.prg04.backend.usuario.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UsuarioConquistaDao extends JpaRepository<UsuarioConquista, Long> {

    List<UsuarioConquista> findByUsuario(Usuario usuario);
}
