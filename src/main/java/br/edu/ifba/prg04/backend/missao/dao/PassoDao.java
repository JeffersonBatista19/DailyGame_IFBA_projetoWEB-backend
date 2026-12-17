package br.edu.ifba.prg04.backend.missao.dao;

import br.edu.ifba.prg04.backend.missao.entity.Missao;
import br.edu.ifba.prg04.backend.missao.entity.Passo;
import br.edu.ifba.prg04.backend.usuario.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PassoDao extends JpaRepository<Passo, Long> {

    List<Passo> findByMissaoInOrderByIdAsc(Collection<Missao> missoes);

    Optional<Passo> findByIdAndMissaoUsuario(Long id, Usuario usuario);
}
