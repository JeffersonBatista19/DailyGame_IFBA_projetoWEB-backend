package br.edu.ifba.prg04.backend.recompensa.service;

import br.edu.ifba.prg04.backend.infrastructure.exception.ResourceNotFoundException;
import br.edu.ifba.prg04.backend.personagem.service.PersonagemService;
import br.edu.ifba.prg04.backend.recompensa.dao.RecompensaDao;
import br.edu.ifba.prg04.backend.recompensa.dao.ResgateDao;
import br.edu.ifba.prg04.backend.recompensa.dto.RecompensaDto;
import br.edu.ifba.prg04.backend.recompensa.dto.ResgateRespostaDto;
import br.edu.ifba.prg04.backend.recompensa.entity.Recompensa;
import br.edu.ifba.prg04.backend.recompensa.entity.Resgate;
import br.edu.ifba.prg04.backend.usuario.entity.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/** Recompensas criadas pela própria pessoa e trocadas por moedas. Gastar moedas não baixa o nível. */
@Service
@RequiredArgsConstructor
public class RecompensaService {

    private final RecompensaDao recompensaDao;
    private final ResgateDao resgateDao;
    private final PersonagemService personagemService;

    @Transactional(readOnly = true)
    public List<RecompensaDto> listar(Usuario usuario) {
        return recompensaDao.findByUsuarioOrderByIdAsc(usuario).stream().map(RecompensaDto::de).toList();
    }

    @Transactional
    public RecompensaDto criar(Usuario usuario, RecompensaDto dto) {
        Recompensa r = new Recompensa();
        r.setUsuario(usuario);
        r.setTitulo(dto.titulo().trim());
        r.setPreco(dto.preco());
        return RecompensaDto.de(recompensaDao.save(r));
    }

    @Transactional
    public void excluir(Usuario usuario, Long id) {
        recompensaDao.delete(buscar(usuario, id));
    }

    @Transactional
    public ResgateRespostaDto resgatar(Usuario usuario, Long id) {
        Recompensa r = buscar(usuario, id);
        int moedas = personagemService.gastar(usuario, r.getPreco()).getMoedas();
        resgateDao.save(new Resgate(r, LocalDate.now()));
        return new ResgateRespostaDto("Aproveite: " + r.getTitulo() + ". Você mereceu.", moedas);
    }

    private Recompensa buscar(Usuario usuario, Long id) {
        return recompensaDao.findByIdAndUsuario(id, usuario)
                .orElseThrow(() -> new ResourceNotFoundException("Recompensa não encontrada."));
    }
}
