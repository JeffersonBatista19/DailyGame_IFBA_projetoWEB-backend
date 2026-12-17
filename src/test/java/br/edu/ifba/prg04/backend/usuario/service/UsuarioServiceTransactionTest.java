package br.edu.ifba.prg04.backend.usuario.service;

import br.edu.ifba.prg04.backend.usuario.dao.UsuarioIDao;
import br.edu.ifba.prg04.backend.usuario.entity.Usuario;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.test.annotation.DirtiesContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;

/**
 * Teste do @Transactional do UsuarioService.
 *
 * Simula a situação do slide: o usuário é gravado no banco e LOGO DEPOIS
 * acontece um erro. Com @Transactional, a gravação tem que ser desfeita (rollback).
 */
// Aula 21: teste que fiz para provar que o @Transactional faz o rollback.
@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class UsuarioServiceTransactionTest {

    @Autowired
    private UsuarioIService usuarioService;

    // @SpyBean → é o Dao de verdade, mas eu consigo "mexer" no comportamento dele
    @SpyBean
    private UsuarioIDao usuarioDao;

    @Autowired
    private EntityManager entityManager;

    @Test
    @DisplayName("save: se der erro depois de gravar, o @Transactional desfaz tudo")
    void saveFazRollbackQuandoDaErro() {
        long antes = usuarioDao.count();

        // O save do Dao GRAVA de verdade no banco (persist + flush) e só depois lança o erro
        doAnswer(invocacao -> {
            entityManager.persist(invocacao.getArgument(0));
            entityManager.flush();
            throw new RuntimeException("Erro simulado depois de salvar!");
        }).when(usuarioDao).save(any(Usuario.class));

        Usuario novo = new Usuario();
        novo.setNome("Teste Rollback");
        novo.setEmail("rollback@email.com");
        novo.setSenha("123456");
        novo.setStatus("Ativo");

        assertThatThrownBy(() -> usuarioService.save(novo))
                .hasMessage("Erro simulado depois de salvar!");

        // Se não tivesse @Transactional, o usuário teria ficado salvo no banco
        assertThat(usuarioDao.count()).isEqualTo(antes);
        assertThat(usuarioDao.findByEmail("rollback@email.com")).isEmpty();
    }
}
