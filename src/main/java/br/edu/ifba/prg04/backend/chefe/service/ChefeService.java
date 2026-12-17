package br.edu.ifba.prg04.backend.chefe.service;

import br.edu.ifba.prg04.backend.chefe.dao.ChefeDao;
import br.edu.ifba.prg04.backend.chefe.dto.ChefeDto;
import br.edu.ifba.prg04.backend.chefe.dto.ChefeRequestDto;
import br.edu.ifba.prg04.backend.chefe.entity.Chefe;
import br.edu.ifba.prg04.backend.infrastructure.exception.BusinessException;
import br.edu.ifba.prg04.backend.mensagem.entity.Gatilho;
import br.edu.ifba.prg04.backend.mensagem.service.MensagemService;
import br.edu.ifba.prg04.backend.missao.dao.ConclusaoDao;
import br.edu.ifba.prg04.backend.personagem.service.PersonagemService;
import br.edu.ifba.prg04.backend.usuario.entity.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * O chefe da semana. Cada missão concluída na semana é 1 item contra ele.
 * Projeto: não é vencer ou perder. Quanto mais itens, menos vida ele tem;
 * a pessoa escolhe quando enfrentar, e semana fraca só significa um chefe mais forte.
 */
@Service
@RequiredArgsConstructor
public class ChefeService {

    private static final List<String> NOMES = List.of(
            "Monstro da Procrastinação", "Dragão dos Prazos", "Gigante da Pilha de Tarefas");

    private final ChefeDao chefeDao;
    private final ConclusaoDao conclusaoDao;
    private final PersonagemService personagemService;
    private final MensagemService mensagemService;

    @Transactional
    public ChefeDto atual(Usuario usuario) {
        return montar(usuario, obterAtual(usuario), null, 0);
    }

    @Transactional
    public ChefeDto atualizar(Usuario usuario, ChefeRequestDto dto) {
        Chefe c = obterAtual(usuario);
        if (c.getResultado() != null) {
            throw new BusinessException("O chefe desta semana já foi enfrentado.");
        }
        c.setNome(dto.nome().trim());
        c.setMeta(dto.meta());
        chefeDao.save(c);
        return montar(usuario, c, null, 0);
    }

    @Transactional
    public ChefeDto enfrentar(Usuario usuario) {
        Chefe c = obterAtual(usuario);
        if (c.getResultado() != null) {
            throw new BusinessException("Você já enfrentou o chefe desta semana.");
        }
        int dano = dano(usuario, c);
        if (dano == 0) {
            throw new BusinessException("Reúna pelo menos 1 item antes de enfrentar o chefe.");
        }
        c.setResultado(dano);
        chefeDao.save(c);
        int xp = (int) Math.round(dano / 2.0);
        personagemService.ganhar(usuario, xp);
        String mensagem = mensagemService.montar(dano == 100 ? Gatilho.CHEFE_DERROTADO : Gatilho.CHEFE_FERIDO,
                Map.of("chefe", c.getNome()));
        return montar(usuario, c, mensagem, xp);
    }

    // ---------------------------------------------------------------

    private Chefe obterAtual(Usuario usuario) {
        LocalDate semana = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        return chefeDao.findByUsuarioAndSemana(usuario, semana).orElseGet(() -> {
            Chefe c = new Chefe();
            c.setUsuario(usuario);
            c.setNome(NOMES.get(ThreadLocalRandom.current().nextInt(NOMES.size())));
            c.setSemana(semana);
            c.setMeta(chefeDao.findTopByUsuarioOrderBySemanaDesc(usuario).map(Chefe::getMeta).orElse(5));
            return chefeDao.save(c);
        });
    }

    private int itens(Usuario usuario, Chefe c) {
        return (int) conclusaoDao.countByMissaoUsuarioAndDataGreaterThanEqual(usuario, c.getSemana());
    }

    private int dano(Usuario usuario, Chefe c) {
        return (int) Math.min(100, Math.round(itens(usuario, c) * 100.0 / c.getMeta()));
    }

    private ChefeDto montar(Usuario usuario, Chefe c, String mensagem, int xp) {
        return new ChefeDto(c.getId(), c.getNome(), c.getSemana(), c.getMeta(), itens(usuario, c),
                dano(usuario, c), c.getResultado(), mensagem, xp);
    }
}
