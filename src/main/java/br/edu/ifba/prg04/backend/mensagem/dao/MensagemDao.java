package br.edu.ifba.prg04.backend.mensagem.dao;

import br.edu.ifba.prg04.backend.mensagem.entity.Gatilho;
import br.edu.ifba.prg04.backend.mensagem.entity.Mensagem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MensagemDao extends JpaRepository<Mensagem, Long> {

    List<Mensagem> findByGatilhoAndAtivaTrue(Gatilho gatilho);
}
