package br.edu.ifba.prg04.backend.personagem.dao;

import br.edu.ifba.prg04.backend.personagem.entity.Personagem;
import br.edu.ifba.prg04.backend.usuario.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PersonagemDao extends JpaRepository<Personagem, Long> {

    Optional<Personagem> findByUsuario(Usuario usuario);
}
