package br.edu.ifba.prg04.backend.conquista.dao;

import br.edu.ifba.prg04.backend.conquista.entity.Conquista;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConquistaDao extends JpaRepository<Conquista, Long> {
}
