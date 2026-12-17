package br.edu.ifba.prg04.backend.conquista.service;

import br.edu.ifba.prg04.backend.chefe.dao.ChefeDao;
import br.edu.ifba.prg04.backend.conquista.dao.ConquistaDao;
import br.edu.ifba.prg04.backend.conquista.dao.UsuarioConquistaDao;
import br.edu.ifba.prg04.backend.conquista.dto.ConquistaUsuarioDto;
import br.edu.ifba.prg04.backend.conquista.entity.Conquista;
import br.edu.ifba.prg04.backend.conquista.entity.UsuarioConquista;
import br.edu.ifba.prg04.backend.dia.dao.RegistroDiaDao;
import br.edu.ifba.prg04.backend.missao.dao.ConclusaoDao;
import br.edu.ifba.prg04.backend.personagem.service.PersonagemService;
import br.edu.ifba.prg04.backend.recompensa.dao.ResgateDao;
import br.edu.ifba.prg04.backend.usuario.entity.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Confere as conquistas do usuário. Cada conquista tem uma regra METRICA:valor
 * (ex.: MISSOES:5). Ao listar, as que já foram atingidas são desbloqueadas.
 */
@Service
@RequiredArgsConstructor
public class ConquistaService {

    private final ConquistaDao conquistaDao;
    private final UsuarioConquistaDao usuarioConquistaDao;
    private final ConclusaoDao conclusaoDao;
    private final RegistroDiaDao registroDiaDao;
    private final ResgateDao resgateDao;
    private final ChefeDao chefeDao;
    private final PersonagemService personagemService;

    @Transactional
    public List<ConquistaUsuarioDto> listar(Usuario usuario) {
        desbloquear(usuario);
        Map<Long, UsuarioConquista> ganhas = usuarioConquistaDao.findByUsuario(usuario).stream()
                .collect(Collectors.toMap(g -> g.getConquista().getId(), Function.identity()));
        return conquistaDao.findAll(Sort.by("id")).stream().map(c -> {
            UsuarioConquista g = ganhas.get(c.getId());
            return new ConquistaUsuarioDto(c.getId(), c.getTitulo(), c.getDescricao(), g != null,
                    g == null ? null : g.getData());
        }).toList();
    }

    private void desbloquear(Usuario usuario) {
        Set<Long> jaTem = usuarioConquistaDao.findByUsuario(usuario).stream()
                .map(g -> g.getConquista().getId()).collect(Collectors.toSet());
        Map<String, Long> metricas = Map.of(
                "MISSOES", conclusaoDao.countByMissaoUsuario(usuario),
                "NIVEL", (long) personagemService.buscar(usuario).getNivel(),
                "DESCANSOS", registroDiaDao.findByUsuario(usuario).stream()
                        .filter(r -> r.getDescansos() != null && !r.getDescansos().isBlank()).count(),
                "RESGATES", resgateDao.countByRecompensaUsuario(usuario),
                "CHEFES", chefeDao.countByUsuarioAndResultado(usuario, 100));
        for (Conquista c : conquistaDao.findAll()) {
            if (jaTem.contains(c.getId())) {
                continue;
            }
            String[] partes = c.getRegra().split(":");
            Long atual = partes.length == 2 ? metricas.get(partes[0]) : null;
            if (atual != null && atual >= Long.parseLong(partes[1])) {
                usuarioConquistaDao.save(new UsuarioConquista(usuario, c, LocalDate.now()));
            }
        }
    }
}
