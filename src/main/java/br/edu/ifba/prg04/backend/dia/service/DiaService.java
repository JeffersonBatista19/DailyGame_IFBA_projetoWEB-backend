package br.edu.ifba.prg04.backend.dia.service;

import br.edu.ifba.prg04.backend.dia.dao.RegistroDiaDao;
import br.edu.ifba.prg04.backend.dia.dto.RegistroDiaDto;
import br.edu.ifba.prg04.backend.dia.entity.Modo;
import br.edu.ifba.prg04.backend.dia.entity.RegistroDia;
import br.edu.ifba.prg04.backend.mensagem.entity.Gatilho;
import br.edu.ifba.prg04.backend.mensagem.service.MensagemService;
import br.edu.ifba.prg04.backend.missao.dao.ConclusaoDao;
import br.edu.ifba.prg04.backend.missao.entity.Conclusao;
import br.edu.ifba.prg04.backend.personagem.service.PersonagemService;
import br.edu.ifba.prg04.backend.usuario.entity.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/** Como a pessoa está hoje: modo escolhido, descansos (acampamento) e sugestão de descansar. */
@Service
@RequiredArgsConstructor
public class DiaService {

    private final RegistroDiaDao registroDiaDao;
    private final ConclusaoDao conclusaoDao;
    private final PersonagemService personagemService;
    private final MensagemService mensagemService;

    @Transactional(readOnly = true)
    public RegistroDiaDto hoje(Usuario usuario) {
        return montar(usuario, registroDiaDao.findByUsuarioAndData(usuario, LocalDate.now()).orElse(null), null);
    }

    @Transactional
    public RegistroDiaDto definirModo(Usuario usuario, Modo modo) {
        RegistroDia r = obterHoje(usuario, modo);
        r.setModo(modo);
        registroDiaDao.save(r);
        return montar(usuario, r, null);
    }

    /** Dormir, beber água e fazer uma pausa contam como descanso, uma vez por dia cada um. */
    @Transactional
    public RegistroDiaDto descansar(Usuario usuario, String tipo) {
        RegistroDia r = obterHoje(usuario, Modo.DESCANSO);
        List<String> feitos = lista(r.getDescansos());
        String mensagem = null;
        if (!feitos.contains(tipo)) {
            feitos.add(tipo);
            r.setDescansos(String.join(",", feitos));
            registroDiaDao.save(r);
            mensagem = mensagemService.montar(Gatilho.DESCANSO, Map.of());
        }
        return montar(usuario, r, mensagem);
    }

    // ---------------------------------------------------------------

    private RegistroDia obterHoje(Usuario usuario, Modo modoInicial) {
        return registroDiaDao.findByUsuarioAndData(usuario, LocalDate.now()).orElseGet(() -> {
            RegistroDia r = new RegistroDia();
            r.setUsuario(usuario);
            r.setData(LocalDate.now());
            r.setModo(modoInicial);
            return registroDiaDao.save(r);
        });
    }

    private static List<String> lista(String texto) {
        return texto == null || texto.isBlank() ? new ArrayList<>() : new ArrayList<>(Arrays.asList(texto.split(",")));
    }

    private RegistroDiaDto montar(Usuario usuario, RegistroDia hoje, String mensagem) {
        int lenhas = registroDiaDao.findByUsuario(usuario).stream().mapToInt(r -> lista(r.getDescansos()).size()).sum();
        // Projeto: depois de 3 dias sem concluir nada, o app sugere descansar.
        LocalDate referencia = conclusaoDao.findTopByMissaoUsuarioOrderByDataDesc(usuario)
                .map(Conclusao::getData).orElse(personagemService.buscar(usuario).getCriadoEm());
        boolean parada = !referencia.isAfter(LocalDate.now().minusDays(3));
        boolean jaDescansando = hoje != null && hoje.getModo() == Modo.DESCANSO;
        return new RegistroDiaDto(LocalDate.now(), hoje == null ? null : hoje.getModo(),
                hoje == null ? List.of() : lista(hoje.getDescansos()), lenhas, parada && !jaDescansando, mensagem);
    }
}
