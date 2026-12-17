package br.edu.ifba.prg04.backend.personagem.service;

import br.edu.ifba.prg04.backend.cenario.dao.CenarioDao;
import br.edu.ifba.prg04.backend.infrastructure.exception.BusinessException;
import br.edu.ifba.prg04.backend.infrastructure.exception.ResourceNotFoundException;
import br.edu.ifba.prg04.backend.personagem.dao.PersonagemDao;
import br.edu.ifba.prg04.backend.personagem.entity.Personagem;
import br.edu.ifba.prg04.backend.usuario.dao.UsuarioIDao;
import br.edu.ifba.prg04.backend.usuario.entity.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Tudo sobre o personagem: perfil, XP, moedas e cenário de fundo. */
@Service
@RequiredArgsConstructor
public class PersonagemService {

    private final PersonagemDao personagemDao;
    private final CenarioDao cenarioDao;
    private final UsuarioIDao usuarioDao;

    public Personagem buscar(Usuario usuario) {
        return personagemDao.findByUsuario(usuario)
                .orElseThrow(() -> new ResourceNotFoundException("Personagem não encontrado."));
    }

    /** Projeto: XP e moedas sobem juntos. O XP faz subir de nível; as moedas são para gastar. */
    @Transactional
    public Personagem ganhar(Usuario usuario, int valor) {
        Personagem p = buscar(usuario);
        p.setXp(p.getXp() + valor);
        p.setMoedas(p.getMoedas() + valor);
        return personagemDao.save(p);
    }

    @Transactional
    public Personagem gastar(Usuario usuario, int valor) {
        Personagem p = buscar(usuario);
        if (p.getMoedas() < valor) {
            throw new BusinessException("Moedas insuficientes.");
        }
        p.setMoedas(p.getMoedas() - valor);
        return personagemDao.save(p);
    }

    /** Usado no "desfazer": devolve o que a missão tinha dado, se as moedas ainda estiverem lá. */
    @Transactional
    public Personagem estornar(Usuario usuario, int valor) {
        Personagem p = buscar(usuario);
        if (p.getMoedas() < valor) {
            throw new BusinessException("As moedas dessa missão já foram usadas.");
        }
        p.setXp(p.getXp() - valor);
        p.setMoedas(p.getMoedas() - valor);
        return personagemDao.save(p);
    }

    @Transactional
    public Personagem atualizar(Usuario usuario, String nome, String foto) {
        Personagem p = buscar(usuario);
        p.setNome(nome.trim());
        p.setFoto(foto == null || foto.isBlank() ? null : foto);
        return personagemDao.save(p);
    }

    /** Imagem de fundo enviada pela pessoa. Passa a ser usada no lugar do cenário do sistema. */
    @Transactional
    public Personagem definirFundo(Usuario usuario, String fundo) {
        Personagem p = buscar(usuario);
        p.setFundo(fundo);
        escolherCenario(usuario, null);
        return personagemDao.save(p);
    }

    @Transactional
    public Personagem removerFundo(Usuario usuario) {
        Personagem p = buscar(usuario);
        p.setFundo(null);
        return personagemDao.save(p);
    }

    @Transactional
    public void escolherCenario(Usuario usuario, Long cenarioId) {
        Usuario u = usuarioDao.findById(usuario.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado."));
        u.setCenario(cenarioId == null ? null : cenarioDao.findById(cenarioId)
                .filter(c -> c.isAtiva())
                .orElseThrow(() -> new ResourceNotFoundException("Cenário não encontrado.")));
        usuarioDao.save(u);
    }
}
