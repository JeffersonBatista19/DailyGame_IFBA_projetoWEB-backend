package br.edu.ifba.prg04.backend.missao.dao;

import br.edu.ifba.prg04.backend.missao.entity.Conclusao;
import br.edu.ifba.prg04.backend.missao.entity.Missao;
import br.edu.ifba.prg04.backend.usuario.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface ConclusaoDao extends JpaRepository<Conclusao, Long> {

    Optional<Conclusao> findFirstByMissaoOrderByIdDesc(Missao missao);

    long countByMissaoUsuario(Usuario usuario);

    long countByMissaoUsuarioAndDataGreaterThanEqual(Usuario usuario, LocalDate data);

    Optional<Conclusao> findTopByMissaoUsuarioOrderByDataDesc(Usuario usuario);
}
