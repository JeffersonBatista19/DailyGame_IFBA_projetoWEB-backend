package br.edu.ifba.prg04.backend.chefe.dao;

import br.edu.ifba.prg04.backend.chefe.entity.Chefe;
import br.edu.ifba.prg04.backend.usuario.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface ChefeDao extends JpaRepository<Chefe, Long> {

    Optional<Chefe> findByUsuarioAndSemana(Usuario usuario, LocalDate semana);

    Optional<Chefe> findTopByUsuarioOrderBySemanaDesc(Usuario usuario);

    long countByUsuarioAndResultado(Usuario usuario, Integer resultado);

    long countByResultado(Integer resultado);
}
