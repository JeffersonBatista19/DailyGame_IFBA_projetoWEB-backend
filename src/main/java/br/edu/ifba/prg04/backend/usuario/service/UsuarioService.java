package br.edu.ifba.prg04.backend.usuario.service;

import br.edu.ifba.prg04.backend.cenario.dao.CenarioDao;
import br.edu.ifba.prg04.backend.categoria.dao.CategoriaDao;
import br.edu.ifba.prg04.backend.categoria.entity.Categoria;
import br.edu.ifba.prg04.backend.infrastructure.exception.BusinessException;
import br.edu.ifba.prg04.backend.infrastructure.exception.ResourceNotFoundException;
import br.edu.ifba.prg04.backend.personagem.dao.PersonagemDao;
import br.edu.ifba.prg04.backend.personagem.entity.Personagem;
import br.edu.ifba.prg04.backend.usuario.dao.UsuarioIDao;
import br.edu.ifba.prg04.backend.usuario.entity.Papel;
import br.edu.ifba.prg04.backend.usuario.entity.Usuario;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * SERVICE — UsuarioService
 *
 * Implementa as regras de negócio de usuários.
 * Fluxo: Controller → Service → Dao → Banco de dados.
 *
 * Quando algo dá errado, o Service lança uma exceção:
 *   - ResourceNotFoundException → o usuário não existe   → vira HTTP 404
 *   - BusinessException          → regra de negócio      → vira HTTP 400
 * Quem converte a exceção em resposta HTTP é o ApiExceptionHandler.
 *
 * @author Jefferson Batista
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UsuarioService implements UsuarioIService {

    private static final List<String> CATEGORIAS_PADRAO = List.of("Estudo", "Trabalho", "Casa", "Saúde");

    private final UsuarioIDao usuarioDao;
    private final PasswordEncoder passwordEncoder;
    private final PersonagemDao personagemDao;
    private final CategoriaDao categoriaDao;
    private final CenarioDao cenarioDao;

    /** Lista os usuários, uma página por vez. Se vier "busca", filtra por nome ou e-mail. */
    @Override
    public Page<Usuario> findAll(String busca, Pageable pageable) {
        log.info("Buscando usuários: página {} com até {} registros", pageable.getPageNumber(), pageable.getPageSize());
        if (busca == null || busca.isBlank()) {
            return usuarioDao.findAll(pageable);
        }
        return usuarioDao.findByNomeContainingIgnoreCaseOrEmailContainingIgnoreCase(busca.trim(), busca.trim(), pageable);
    }

    /** Busca um usuário pelo id; se não existir, lança 404. */
    @Override
    public Usuario findById(Long id) {
        log.info("Buscando usuário id={}", id);
        return usuarioDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Usuário com id=" + id + " não encontrado."));
    }

    // Aula 21: @Transactional nos métodos que ESCREVEM no banco (save, update, delete).
    // Se der erro no meio, o Spring desfaz tudo (rollback).

    /** Cadastra um novo usuário (pelo cadastro do site ou pelo admin). */
    @Override
    @Transactional
    public Usuario save(Usuario usuario) {
        usuario.setEmail(normalizar(usuario.getEmail()));
        validarEmailUnico(usuario.getEmail(), null);

        if (isBlank(usuario.getStatus())) {
            usuario.setStatus("Ativo");
        }
        if (usuario.getPapel() == null) {
            usuario.setPapel(Papel.USER);
        }
        // Projeto: quem chega já vê um cenário de fundo (o primeiro ativo). Depois pode trocar no Personagem.
        if (usuario.getCenario() == null) {
            cenarioDao.findByAtivaTrueOrderByIdAsc().stream().findFirst().ifPresent(usuario::setCenario);
        }
        // Projeto: a senha é guardada criptografada (BCrypt), nunca em texto puro.
        usuario.setSenha(passwordEncoder.encode(usuario.getSenha()));

        log.info("Salvando novo usuário: {}", usuario.getNome());
        Usuario salvo = usuarioDao.save(usuario);

        // Projeto: todo usuário novo ganha um personagem e as categorias padrão (Usuario 1:1 Personagem).
        Personagem personagem = new Personagem();
        personagem.setUsuario(salvo);
        personagem.setNome(salvo.getNome().split(" ")[0]);
        personagemDao.save(personagem);
        categoriaDao.saveAll(CATEGORIAS_PADRAO.stream().map(nome -> new Categoria(salvo, nome)).toList());
        return salvo;
    }

    /**
     * Atualiza um usuário existente.
     * Assim como no slide do professor, o id vem DENTRO do JSON (corpo da requisição).
     */
    @Override
    @Transactional
    public Usuario update(Usuario usuario) {
        // Garante que o usuário existe (senão → 404)
        Usuario existente = findById(usuario.getId());

        String email = normalizar(usuario.getEmail());
        validarEmailUnico(email, existente.getId());

        existente.setNome(usuario.getNome());
        existente.setEmail(email);
        if (!isBlank(usuario.getStatus())) {
            existente.setStatus(usuario.getStatus());
        }
        // Projeto: o admin pode mudar o papel; se não vier, mantém o atual.
        if (usuario.getPapel() != null) {
            existente.setPapel(usuario.getPapel());
        }
        // A senha só muda se uma nova for enviada (e também é criptografada)
        if (!isBlank(usuario.getSenha())) {
            existente.setSenha(passwordEncoder.encode(usuario.getSenha()));
        }

        log.info("Atualizando usuário id={}", existente.getId());
        return usuarioDao.save(existente);
    }

    /** Remove um usuário pelo id; se não existir, lança 404. Os dados dele somem junto (cascata no banco). */
    @Override
    @Transactional
    public void delete(Long id) {
        Usuario usuario = findById(id);
        log.info("Removendo usuário id={}", id);
        usuarioDao.delete(usuario);
    }

    // ---------------------------------------------------------------
    // Métodos auxiliares
    // ---------------------------------------------------------------

    /** O e-mail não pode pertencer a OUTRO usuário (idAtual = quem está sendo editado). */
    private void validarEmailUnico(String email, Long idAtual) {
        usuarioDao.findByEmail(email).ifPresent(outro -> {
            if (!outro.getId().equals(idAtual)) {
                throw new BusinessException("Já existe um usuário com o e-mail: " + email);
            }
        });
    }

    private String normalizar(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }

    private boolean isBlank(String valor) {
        return valor == null || valor.isBlank();
    }
}
