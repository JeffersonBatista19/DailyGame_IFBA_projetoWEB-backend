package br.edu.ifba.prg04.backend.recompensa.dao;

import br.edu.ifba.prg04.backend.recompensa.entity.Resgate;
import br.edu.ifba.prg04.backend.usuario.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResgateDao extends JpaRepository<Resgate, Long> {

    long countByRecompensaUsuario(Usuario usuario);
}
