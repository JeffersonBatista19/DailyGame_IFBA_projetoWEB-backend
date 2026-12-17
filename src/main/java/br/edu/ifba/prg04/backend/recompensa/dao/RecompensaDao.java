package br.edu.ifba.prg04.backend.recompensa.dao;

import br.edu.ifba.prg04.backend.recompensa.entity.Recompensa;
import br.edu.ifba.prg04.backend.usuario.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RecompensaDao extends JpaRepository<Recompensa, Long> {

    List<Recompensa> findByUsuarioOrderByIdAsc(Usuario usuario);

    Optional<Recompensa> findByIdAndUsuario(Long id, Usuario usuario);
}
