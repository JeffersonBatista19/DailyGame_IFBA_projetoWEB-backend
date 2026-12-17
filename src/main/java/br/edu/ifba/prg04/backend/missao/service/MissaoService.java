package br.edu.ifba.prg04.backend.missao.service;

import br.edu.ifba.prg04.backend.categoria.dao.CategoriaDao;
import br.edu.ifba.prg04.backend.infrastructure.exception.BusinessException;
import br.edu.ifba.prg04.backend.infrastructure.exception.ResourceNotFoundException;
import br.edu.ifba.prg04.backend.mensagem.entity.Gatilho;
import br.edu.ifba.prg04.backend.mensagem.service.MensagemService;
import br.edu.ifba.prg04.backend.missao.dao.ConclusaoDao;
import br.edu.ifba.prg04.backend.missao.dao.MissaoDao;
import br.edu.ifba.prg04.backend.missao.dao.PassoDao;
import br.edu.ifba.prg04.backend.missao.dto.ConclusaoRespostaDto;
import br.edu.ifba.prg04.backend.missao.dto.MissaoDto;
import br.edu.ifba.prg04.backend.missao.dto.MissaoRequestDto;
import br.edu.ifba.prg04.backend.missao.entity.Conclusao;
import br.edu.ifba.prg04.backend.missao.entity.Missao;
import br.edu.ifba.prg04.backend.missao.entity.Passo;
import br.edu.ifba.prg04.backend.missao.entity.Tipo;
import br.edu.ifba.prg04.backend.personagem.entity.Personagem;
import br.edu.ifba.prg04.backend.personagem.service.PersonagemService;
import br.edu.ifba.prg04.backend.usuario.entity.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Missões, passos e a regra que separa main quests de side quests. */
@Service
@RequiredArgsConstructor
public class MissaoService {

    private final MissaoDao missaoDao;
    private final PassoDao passoDao;
    private final CategoriaDao categoriaDao;
    private final ConclusaoDao conclusaoDao;
    private final PersonagemService personagemService;
    private final MensagemService mensagemService;

    // ---------------------------------------------------------------
    // Prioridade automática: main ou side
    // ---------------------------------------------------------------
    // Projeto: a pessoa só diz se tem prazo e o que acontece se não fizer.
    // Prazo hoje (ou já passou) = 3 pontos, até 3 dias = 2, até 7 dias = 1.
    // Impacto soma de 0 a 3. Com 3 pontos ou mais vira candidata a main quest.

    static int pontosPrazo(Missao m) {
        if (m.getPrazo() == null) {
            return 0;
        }
        long dias = ChronoUnit.DAYS.between(LocalDate.now(), m.getPrazo());
        return dias <= 0 ? 3 : dias <= 3 ? 2 : dias <= 7 ? 1 : 0;
    }

    static int pontos(Missao m) {
        return pontosPrazo(m) + m.getImpacto();
    }

    /** No máximo 3 main quests por dia. As que já foram concluídas hoje também ocupam vaga. */
    Set<Long> mains(List<Missao> todas) {
        LocalDate hoje = LocalDate.now();
        long feitasHoje = todas.stream()
                .filter(m -> hoje.equals(m.getConcluidaEm()) && m.getTipoConcluida() == Tipo.MAIN).count();
        List<Missao> abertas = todas.stream().filter(m -> m.getConcluidaEm() == null).toList();
        List<Missao> forcadas = abertas.stream().filter(m -> m.getForcado() == Tipo.MAIN).toList();
        long vagas = Math.max(0, 3 - feitasHoje - forcadas.size());
        Stream<Missao> automaticas = abertas.stream()
                .filter(m -> m.getForcado() == null && pontos(m) >= 3)
                .sorted(Comparator.comparingInt(MissaoService::pontos).reversed())
                .limit(vagas);
        return Stream.concat(forcadas.stream(), automaticas).map(Missao::getId).collect(Collectors.toSet());
    }

    // ---------------------------------------------------------------
    // Consultas e cadastro
    // ---------------------------------------------------------------

    @Transactional(readOnly = true)
    public List<MissaoDto> listar(Usuario usuario) {
        List<Missao> todas = missaoDao.findByUsuarioOrderByIdAsc(usuario);
        Set<Long> mains = mains(todas);
        Map<Long, List<Passo>> passos = todas.isEmpty() ? Map.of()
                : passoDao.findByMissaoInOrderByIdAsc(todas).stream()
                        .collect(Collectors.groupingBy(p -> p.getMissao().getId()));
        return todas.stream()
                .map(m -> MissaoDto.de(m, mains.contains(m.getId()), pontosPrazo(m) == 3 && m.getPrazo() != null,
                        passos.getOrDefault(m.getId(), List.of())))
                .toList();
    }

    @Transactional
    public MissaoDto criar(Usuario usuario, MissaoRequestDto dto) {
        Missao m = new Missao();
        m.setUsuario(usuario);
        m.setTitulo(dto.titulo().trim());
        m.setPrazo(dto.prazo());
        m.setImpacto(dto.impacto() == null ? 1 : dto.impacto());
        if (dto.categoriaId() != null) {
            m.setCategoria(categoriaDao.findByIdAndUsuario(dto.categoriaId(), usuario)
                    .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada.")));
        }
        missaoDao.save(m);
        if (dto.passos() != null) {
            passoDao.saveAll(dto.passos().stream().map(t -> new Passo(m, t.trim())).toList());
        }
        return achar(usuario, m.getId());
    }

    @Transactional
    public void excluir(Usuario usuario, Long id) {
        missaoDao.delete(buscar(usuario, id));
    }

    /** Escolha manual de main ou side. Tipo vazio volta para o cálculo automático. */
    @Transactional
    public MissaoDto definirTipo(Usuario usuario, Long id, Tipo tipo) {
        Missao m = buscar(usuario, id);
        if (m.getConcluidaEm() != null) {
            throw new BusinessException("Essa missão já foi concluída.");
        }
        if (tipo == Tipo.MAIN) {
            long jaForcadas = missaoDao.findByUsuarioOrderByIdAsc(usuario).stream()
                    .filter(x -> x.getConcluidaEm() == null && x.getForcado() == Tipo.MAIN && !x.getId().equals(id))
                    .count();
            if (jaForcadas >= 3) {
                throw new BusinessException("Já são 3 main quests. Tire uma antes.");
            }
        }
        m.setForcado(tipo);
        missaoDao.save(m);
        return achar(usuario, id);
    }

    // ---------------------------------------------------------------
    // Concluir, desfazer e passos
    // ---------------------------------------------------------------

    @Transactional
    public ConclusaoRespostaDto concluir(Usuario usuario, Long id) {
        Missao m = buscar(usuario, id);
        if (m.getConcluidaEm() != null) {
            throw new BusinessException("Essa missão já foi concluída.");
        }
        Tipo tipo = mains(missaoDao.findByUsuarioOrderByIdAsc(usuario)).contains(id) ? Tipo.MAIN : Tipo.SIDE;
        int ganho = tipo == Tipo.MAIN ? 30 : 15;
        int nivelAntes = personagemService.buscar(usuario).getNivel();

        m.setConcluidaEm(LocalDate.now());
        m.setTipoConcluida(tipo);
        m.setXpGanho(ganho);
        missaoDao.save(m);
        conclusaoDao.save(new Conclusao(m, LocalDate.now(), ganho, tipo));
        Personagem p = personagemService.ganhar(usuario, ganho);

        boolean subiu = p.getNivel() > nivelAntes;
        Map<String, Object> valores = new HashMap<>();
        valores.put("n", conclusaoDao.countByMissaoUsuario(usuario));
        valores.put("categoria", m.getCategoria() == null ? "sua rotina" : m.getCategoria().getNome());
        valores.put("nivel", p.getNivel());
        String mensagem = subiu ? "Você chegou ao nível " + p.getNivel() + "!"
                : mensagemService.montar(Gatilho.MISSAO, valores);
        return new ConclusaoRespostaDto(ganho, p.getNivel(), subiu, mensagem);
    }

    /** Desfazer serve para corrigir um clique errado: devolve o XP daquela missão. */
    @Transactional
    public void desfazer(Usuario usuario, Long id) {
        Missao m = buscar(usuario, id);
        if (m.getConcluidaEm() == null) {
            throw new BusinessException("Essa missão ainda não foi concluída.");
        }
        personagemService.estornar(usuario, m.getXpGanho());
        conclusaoDao.findFirstByMissaoOrderByIdDesc(m).ifPresent(conclusaoDao::delete);
        m.setConcluidaEm(null);
        m.setTipoConcluida(null);
        m.setXpGanho(0);
        missaoDao.save(m);
    }

    @Transactional
    public ConclusaoRespostaDto concluirPasso(Usuario usuario, Long passoId) {
        Passo passo = passoDao.findByIdAndMissaoUsuario(passoId, usuario)
                .orElseThrow(() -> new ResourceNotFoundException("Passo não encontrado."));
        if (passo.isFeito()) {
            throw new BusinessException("Esse passo já foi concluído.");
        }
        passo.setFeito(true);
        passoDao.save(passo);
        Personagem p = personagemService.ganhar(usuario, 5);
        return new ConclusaoRespostaDto(5, p.getNivel(), false, mensagemService.montar(Gatilho.PASSO, Map.of()));
    }

    // ---------------------------------------------------------------

    private Missao buscar(Usuario usuario, Long id) {
        return missaoDao.findByIdAndUsuario(id, usuario)
                .orElseThrow(() -> new ResourceNotFoundException("Missão não encontrada."));
    }

    private MissaoDto achar(Usuario usuario, Long id) {
        return listar(usuario).stream().filter(m -> m.id().equals(id)).findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Missão não encontrada."));
    }
}
