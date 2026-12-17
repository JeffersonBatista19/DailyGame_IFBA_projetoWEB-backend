package br.edu.ifba.prg04.backend.dia.dao;

import br.edu.ifba.prg04.backend.dia.entity.Modo;
import br.edu.ifba.prg04.backend.dia.entity.RegistroDia;
import br.edu.ifba.prg04.backend.usuario.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface RegistroDiaDao extends JpaRepository<RegistroDia, Long> {

    Optional<RegistroDia> findByUsuarioAndData(Usuario usuario, LocalDate data);

    List<RegistroDia> findByUsuario(Usuario usuario);

    long countByModo(Modo modo);
}
