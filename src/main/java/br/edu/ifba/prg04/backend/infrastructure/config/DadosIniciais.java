package br.edu.ifba.prg04.backend.infrastructure.config;

import br.edu.ifba.prg04.backend.cenario.dao.CenarioDao;
import br.edu.ifba.prg04.backend.cenario.entity.Cenario;
import br.edu.ifba.prg04.backend.conquista.dao.ConquistaDao;
import br.edu.ifba.prg04.backend.conquista.entity.Conquista;
import br.edu.ifba.prg04.backend.mensagem.dao.MensagemDao;
import br.edu.ifba.prg04.backend.mensagem.entity.Gatilho;
import br.edu.ifba.prg04.backend.mensagem.entity.Mensagem;
import br.edu.ifba.prg04.backend.usuario.dao.UsuarioIDao;
import br.edu.ifba.prg04.backend.usuario.entity.Papel;
import br.edu.ifba.prg04.backend.usuario.entity.Usuario;
import br.edu.ifba.prg04.backend.usuario.service.UsuarioIService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Dados que existem logo que a aplicação sobe (o banco H2 começa vazio a cada vez).
 *
 * Projeto: troquei o data.sql por esta classe, porque as senhas precisam ser criptografadas
 * (BCrypt) e isso é mais fácil de fazer em Java. Aqui nascem o administrador, alguns usuários
 * de exemplo e o conteúdo inicial do jogo (conquistas, mensagens e cenários).
 */
@Component
@RequiredArgsConstructor
public class DadosIniciais implements CommandLineRunner {

    private final UsuarioIDao usuarioDao;
    private final UsuarioIService usuarioService;
    private final ConquistaDao conquistaDao;
    private final MensagemDao mensagemDao;
    private final CenarioDao cenarioDao;

    @Value("${app.admin.email:admin@rotina.com}")
    private String emailAdmin;

    @Value("${app.admin.senha:admin123}")
    private String senhaAdmin;

    @Override
    public void run(String... args) {
        // Projeto: os cenários vêm primeiro, para os usuários criados depois já ganharem um fundo padrão.
        if (cenarioDao.count() == 0) {
            cenario("Fliperama", "/cenarios/fliperama.jpg", "Foto do Pexels (pexels.com/photo/30512715)");
            cenario("Floresta de outono", "/cenarios/floresta-outono.jpg", "Foto do Pexels (pexels.com/photo/40708208)");
            cenario("Dunas", "/cenarios/dunas.jpg", "Foto do Pexels (pexels.com/photo/38986386)");
            cenario("Pinheiros à beira-mar", "/cenarios/pinheiros-mar.jpg", "Foto do Pexels (pexels.com/photo/36780848)");
        }
        if (usuarioDao.count() == 0) {
            criarUsuario("Ana Souza", "ana.souza@email.com", "Ativo", Papel.USER);
            criarUsuario("Bruno Lima", "bruno.lima@email.com", "Ativo", Papel.USER);
            criarUsuario("Carla Dias", "carla.dias@email.com", "Inativo", Papel.USER);
            criarUsuario("Diego Alves", "diego.alves@email.com", "Ativo", Papel.USER);
            criarUsuario("Elaine Rocha", "elaine.rocha@email.com", "Pendente", Papel.USER);
        }
        if (usuarioDao.findByEmail(emailAdmin).isEmpty()) {
            Usuario admin = new Usuario();
            admin.setNome("Administrador");
            admin.setEmail(emailAdmin);
            admin.setSenha(senhaAdmin);
            admin.setStatus("Ativo");
            admin.setPapel(Papel.ADMIN);
            usuarioService.save(admin);
        }
        if (conquistaDao.count() == 0) {
            conquista("Primeiro passo", "Conclua 1 missão", "MISSOES:1");
            conquista("Em ritmo", "Conclua 5 missões", "MISSOES:5");
            conquista("Descanso também conta", "Registre um descanso", "DESCANSOS:1");
            conquista("Veterano", "Chegue ao nível 3", "NIVEL:3");
            conquista("Mimo merecido", "Resgate uma recompensa", "RESGATES:1");
            conquista("Caça-chefes", "Derrote um chefe da semana", "CHEFES:1");
        }
        if (mensagemDao.count() == 0) {
            mensagem(Gatilho.MISSAO, "Mais uma! {n} missões no total.");
            mensagem(Gatilho.MISSAO, "Já são {n} missões concluídas. Você está evoluindo.");
            mensagem(Gatilho.MISSAO, "Mais uma de {categoria} no bolso. Orgulhe-se do caminho.");
            mensagem(Gatilho.PASSO, "Um passo de cada vez.");
            mensagem(Gatilho.PASSO, "Pequenos passos também são progresso.");
            mensagem(Gatilho.DESCANSO, "Mais lenha na fogueira. Descansar também faz parte.");
            mensagem(Gatilho.DESCANSO, "Recuperar as forças faz parte da jornada.");
            mensagem(Gatilho.CHEFE_DERROTADO, "Você derrotou {chefe}! Semana que vem tem outro.");
            mensagem(Gatilho.CHEFE_FERIDO, "{chefe} fugiu ferido. Sem problema, a semana foi sua.");
        }
    }

    private void criarUsuario(String nome, String email, String status, Papel papel) {
        Usuario u = new Usuario();
        u.setNome(nome);
        u.setEmail(email);
        u.setSenha("senha123");
        u.setStatus(status);
        u.setPapel(papel);
        usuarioService.save(u);
    }

    private void conquista(String titulo, String descricao, String regra) {
        Conquista c = new Conquista();
        c.setTitulo(titulo);
        c.setDescricao(descricao);
        c.setRegra(regra);
        conquistaDao.save(c);
    }

    private void mensagem(Gatilho gatilho, String texto) {
        Mensagem m = new Mensagem();
        m.setGatilho(gatilho);
        m.setTexto(texto);
        mensagemDao.save(m);
    }

    // Projeto: os arquivos ficam na pasta public/cenarios do React (o caminho é relativo ao site).
    private void cenario(String nome, String arquivo, String credito) {
        Cenario c = new Cenario();
        c.setNome(nome);
        c.setArquivo(arquivo);
        c.setCredito(credito);
        cenarioDao.save(c);
    }
}
