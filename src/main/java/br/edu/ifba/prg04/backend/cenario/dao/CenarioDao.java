package br.edu.ifba.prg04.backend.cenario.dao;

import br.edu.ifba.prg04.backend.cenario.entity.Cenario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CenarioDao extends JpaRepository<Cenario, Long> {

    List<Cenario> findByAtivaTrueOrderByIdAsc();
}
