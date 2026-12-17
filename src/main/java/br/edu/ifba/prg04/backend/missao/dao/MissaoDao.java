package br.edu.ifba.prg04.backend.missao.dao;

import br.edu.ifba.prg04.backend.missao.entity.Missao;
import br.edu.ifba.prg04.backend.usuario.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MissaoDao extends JpaRepository<Missao, Long> {

    List<Missao> findByUsuarioOrderByIdAsc(Usuario usuario);

    Optional<Missao> findByIdAndUsuario(Long id, Usuario usuario);
}
