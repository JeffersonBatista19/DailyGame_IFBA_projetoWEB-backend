package br.edu.ifba.prg04.backend.admin.service;

import br.edu.ifba.prg04.backend.admin.dto.EstatisticasDto;
import br.edu.ifba.prg04.backend.cenario.dao.CenarioDao;
import br.edu.ifba.prg04.backend.cenario.dto.CenarioDto;
import br.edu.ifba.prg04.backend.cenario.entity.Cenario;
import br.edu.ifba.prg04.backend.chefe.dao.ChefeDao;
import br.edu.ifba.prg04.backend.conquista.dao.ConquistaDao;
import br.edu.ifba.prg04.backend.conquista.dto.ConquistaDto;
import br.edu.ifba.prg04.backend.conquista.entity.Conquista;
import br.edu.ifba.prg04.backend.dia.dao.RegistroDiaDao;
import br.edu.ifba.prg04.backend.dia.entity.Modo;
import br.edu.ifba.prg04.backend.infrastructure.exception.ResourceNotFoundException;
import br.edu.ifba.prg04.backend.mensagem.dao.MensagemDao;
import br.edu.ifba.prg04.backend.mensagem.dto.MensagemDto;
import br.edu.ifba.prg04.backend.mensagem.entity.Mensagem;
import br.edu.ifba.prg04.backend.missao.dao.ConclusaoDao;
import br.edu.ifba.prg04.backend.recompensa.dao.ResgateDao;
import br.edu.ifba.prg04.backend.usuario.dao.UsuarioIDao;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Conteúdo do jogo que o admin gerencia (conquistas, mensagens e cenários) e os números gerais.
 * Projeto: assim dá para colocar uma frase ou um cenário novo sem mexer no código.
 */
@Service
@RequiredArgsConstructor
public class AdminService {

    private final ConquistaDao conquistaDao;
    private final MensagemDao mensagemDao;
    private final CenarioDao cenarioDao;
    private final UsuarioIDao usuarioDao;
    private final ConclusaoDao conclusaoDao;
    private final ChefeDao chefeDao;
    private final RegistroDiaDao registroDiaDao;
    private final ResgateDao resgateDao;

    // ---- Conquistas
    public List<ConquistaDto> listarConquistas() {
        return conquistaDao.findAll(Sort.by("id")).stream().map(ConquistaDto::de).toList();
    }

    @Transactional
    public ConquistaDto salvarConquista(Long id, ConquistaDto dto) {
        Conquista c = id == null ? new Conquista() : conquistaDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Conquista não encontrada."));
        c.setTitulo(dto.titulo().trim());
        c.setDescricao(dto.descricao().trim());
        c.setRegra(dto.regra().trim().toUpperCase());
        return ConquistaDto.de(conquistaDao.save(c));
    }

    @Transactional
    public void excluirConquista(Long id) {
        conquistaDao.delete(conquistaDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Conquista não encontrada.")));
    }

    // ---- Mensagens
    public List<MensagemDto> listarMensagens() {
        return mensagemDao.findAll(Sort.by("id")).stream().map(MensagemDto::de).toList();
    }

    @Transactional
    public MensagemDto salvarMensagem(Long id, MensagemDto dto) {
        Mensagem m = id == null ? new Mensagem() : mensagemDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mensagem não encontrada."));
        m.setTexto(dto.texto().trim());
        m.setGatilho(dto.gatilho());
        m.setAtiva(dto.ativa());
        return MensagemDto.de(mensagemDao.save(m));
    }

    @Transactional
    public void excluirMensagem(Long id) {
        mensagemDao.delete(mensagemDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mensagem não encontrada.")));
    }

    // ---- Cenários
    public List<CenarioDto> listarCenarios() {
        return cenarioDao.findAll(Sort.by("id")).stream().map(CenarioDto::de).toList();
    }

    @Transactional
    public CenarioDto salvarCenario(Long id, CenarioDto dto) {
        Cenario c = id == null ? new Cenario() : cenarioDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cenário não encontrado."));
        c.setNome(dto.nome().trim());
        c.setArquivo(dto.arquivo().trim());
        c.setCredito(dto.credito() == null || dto.credito().isBlank() ? null : dto.credito().trim());
        c.setAtiva(dto.ativa());
        return CenarioDto.de(cenarioDao.save(c));
    }

    @Transactional
    public void excluirCenario(Long id) {
        cenarioDao.delete(cenarioDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cenário não encontrado.")));
    }

    // ---- Números gerais (sem dados pessoais)
    public EstatisticasDto estatisticas() {
        return new EstatisticasDto(usuarioDao.count(), usuarioDao.countByStatus("Ativo"), conclusaoDao.count(),
                chefeDao.countByResultado(100), registroDiaDao.countByModo(Modo.DESCANSO), resgateDao.count());
    }
}
