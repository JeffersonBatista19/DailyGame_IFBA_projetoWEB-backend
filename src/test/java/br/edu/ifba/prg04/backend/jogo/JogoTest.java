package br.edu.ifba.prg04.backend.jogo;

import br.edu.ifba.prg04.backend.ApiTestBase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Projeto: testa o jogo de ponta a ponta: missões, passos, chefe, modos, recompensas, conquistas e conteúdo do admin. */
class JogoTest extends ApiTestBase {

    private final String hoje = LocalDate.now().toString();

    private int criarMissao(String token, String titulo, String prazo, int impacto) throws Exception {
        String json = "{\"titulo\":\"" + titulo + "\",\"impacto\":" + impacto
                + (prazo == null ? "" : ",\"prazo\":\"" + prazo + "\"") + "}";
        MvcResult r = mockMvc.perform(POST("/missoes", token, json)).andExpect(status().isCreated()).andReturn();
        Integer id = ler(r, "$.id");
        return id;
    }

    @Test
    @DisplayName("Missões: prioridade automática, no máximo 3 main quests e escolha manual")
    void prioridade() throws Exception {
        String t = cadastrar("Maria Souza", "maria@email.com", "123456");
        int a = criarMissao(t, "Prazo hoje 1", hoje, 3);
        criarMissao(t, "Prazo hoje 2", hoje, 3);
        criarMissao(t, "Prazo hoje 3", hoje, 3);
        int d = criarMissao(t, "Prazo hoje 4", hoje, 3);
        int solta = criarMissao(t, "Sem prazo e sem pressa", null, 0);

        // 4 candidatas, mas só 3 vagas de main por dia
        mockMvc.perform(GET("/missoes", t))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.tipo=='MAIN')]", hasSize(3)))
                .andExpect(jsonPath("$[?(@.id==" + solta + ")].tipo").value("SIDE"));

        // a pessoa pode mandar uma missão para side, e a quarta candidata ocupa a vaga
        mockMvc.perform(PUT("/missoes/" + a + "/tipo", t, "{\"tipo\":\"SIDE\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.tipo").value("SIDE")).andExpect(jsonPath("$.escolhaManual").value(true));
        mockMvc.perform(GET("/missoes", t)).andExpect(jsonPath("$[?(@.id==" + d + ")].tipo").value("MAIN"));

        // e volta para o automático
        mockMvc.perform(PUT("/missoes/" + a + "/tipo", t, "{}")).andExpect(jsonPath("$.escolhaManual").value(false));
    }

    @Test
    @DisplayName("Concluir missão e passo dá XP e moedas, desfazer devolve, e cada pessoa só vê as suas")
    void concluirEDesfazer() throws Exception {
        String t = cadastrar("Maria Souza", "maria@email.com", "123456");
        MvcResult r = mockMvc.perform(POST("/missoes", t,
                        "{\"titulo\":\"Entregar trabalho\",\"prazo\":\"" + hoje + "\",\"impacto\":3,\"categoriaId\":null,\"passos\":[\"Ler\",\"Escrever\"]}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipo").value("MAIN"))
                .andExpect(jsonPath("$.passos", hasSize(2))).andReturn();
        Integer main = ler(r, "$.id");
        Integer passo = ler(r, "$.passos[0].id");
        int side = criarMissao(t, "Organizar a mesa", null, 0);

        mockMvc.perform(POST("/missoes/passos/" + passo + "/concluir", t, "{}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.xpGanho").value(5));
        mockMvc.perform(POST("/missoes/passos/" + passo + "/concluir", t, "{}")).andExpect(status().isBadRequest());

        mockMvc.perform(POST("/missoes/" + main + "/concluir", t, "{}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.xpGanho").value(30)).andExpect(jsonPath("$.mensagem").isNotEmpty());
        mockMvc.perform(POST("/missoes/" + side + "/concluir", t, "{}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.xpGanho").value(15));
        mockMvc.perform(POST("/missoes/" + side + "/concluir", t, "{}")).andExpect(status().isBadRequest());
        mockMvc.perform(GET("/personagem", t)).andExpect(jsonPath("$.xp").value(50)).andExpect(jsonPath("$.moedas").value(50));

        // desfazer um clique errado devolve o XP daquela missão
        mockMvc.perform(POST("/missoes/" + side + "/desfazer", t, "{}")).andExpect(status().isNoContent());
        mockMvc.perform(GET("/personagem", t)).andExpect(jsonPath("$.xp").value(35));

        // outra pessoa não enxerga nem mexe nas missões da Maria
        String outra = cadastrar("João Pedro", "joao@email.com", "123456");
        mockMvc.perform(GET("/missoes", outra)).andExpect(jsonPath("$", hasSize(0)));
        mockMvc.perform(POST("/missoes/" + main + "/desfazer", outra, "{}")).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Subir de nível e conquistas desbloqueadas automaticamente")
    void nivelEConquistas() throws Exception {
        String t = cadastrar("Maria Souza", "maria@email.com", "123456");
        mockMvc.perform(GET("/conquistas", t)).andExpect(jsonPath("$[?(@.conquistada==true)]", hasSize(0)));

        // 4 missões main = 120 XP: passa do nível 1 para o 2
        for (int i = 1; i <= 4; i++) {
            int id = criarMissao(t, "Missão " + i, hoje, 3);
            mockMvc.perform(POST("/missoes/" + id + "/concluir", t, "{}")).andExpect(status().isOk());
        }
        mockMvc.perform(GET("/personagem", t)).andExpect(jsonPath("$.nivel").value(2));
        mockMvc.perform(GET("/conquistas", t))
                .andExpect(jsonPath("$[?(@.conquistada==true)].titulo", hasItem("Primeiro passo")));
    }

    @Test
    @DisplayName("Chefe da semana: cada missão tira vida, enfrenta quando quiser e só uma vez")
    void chefe() throws Exception {
        String t = cadastrar("Maria Souza", "maria@email.com", "123456");
        mockMvc.perform(GET("/chefe", t)).andExpect(jsonPath("$.itens").value(0)).andExpect(jsonPath("$.meta").value(5));
        mockMvc.perform(POST("/chefe/enfrentar", t, "{}")).andExpect(status().isBadRequest());

        mockMvc.perform(PUT("/chefe", t, "{\"nome\":\"A ida ao banco\",\"meta\":2}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.nome").value("A ida ao banco"));

        int id = criarMissao(t, "Ir ao banco", hoje, 3);
        mockMvc.perform(POST("/missoes/" + id + "/concluir", t, "{}")).andExpect(status().isOk());
        mockMvc.perform(GET("/chefe", t)).andExpect(jsonPath("$.itens").value(1)).andExpect(jsonPath("$.dano").value(50));

        // foge ferido: ganha XP proporcional (50% de 50 = 25) e o chefe fecha a semana
        mockMvc.perform(POST("/chefe/enfrentar", t, "{}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.resultado").value(50))
                .andExpect(jsonPath("$.xpGanho").value(25)).andExpect(jsonPath("$.mensagem").isNotEmpty());
        mockMvc.perform(POST("/chefe/enfrentar", t, "{}")).andExpect(status().isBadRequest());
        mockMvc.perform(PUT("/chefe", t, "{\"nome\":\"Outro\",\"meta\":3}")).andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Dia: pergunta do dia, modo descanso e acampamento")
    void dia() throws Exception {
        String t = cadastrar("Maria Souza", "maria@email.com", "123456");
        mockMvc.perform(GET("/dia", t)).andExpect(jsonPath("$.modo").value(nullValue()))
                .andExpect(jsonPath("$.sugerirDescanso").value(false));

        mockMvc.perform(PUT("/dia/modo", t, "{\"modo\":\"CALMO\"}")).andExpect(jsonPath("$.modo").value("CALMO"));
        mockMvc.perform(PUT("/dia/modo", t, "{\"modo\":\"INVALIDO\"}")).andExpect(status().isBadRequest());

        mockMvc.perform(POST("/dia/descansar", t, "{\"tipo\":\"agua\"}"))
                .andExpect(jsonPath("$.descansos[0]").value("agua")).andExpect(jsonPath("$.lenhas").value(1))
                .andExpect(jsonPath("$.mensagem").isNotEmpty());
        // o mesmo descanso não conta duas vezes no dia
        mockMvc.perform(POST("/dia/descansar", t, "{\"tipo\":\"agua\"}")).andExpect(jsonPath("$.lenhas").value(1));
        mockMvc.perform(POST("/dia/descansar", t, "{\"tipo\":\"dormir\"}")).andExpect(jsonPath("$.lenhas").value(2));
        mockMvc.perform(POST("/dia/descansar", t, "{\"tipo\":\"voar\"}")).andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Recompensas: criar, resgatar com moedas e não gastar o que não tem")
    void recompensas() throws Exception {
        String t = cadastrar("Maria Souza", "maria@email.com", "123456");
        MvcResult r = mockMvc.perform(POST("/recompensas", t, "{\"titulo\":\"1 episódio de série\",\"preco\":20}"))
                .andExpect(status().isCreated()).andReturn();
        Integer id = ler(r, "$.id");
        mockMvc.perform(POST("/recompensas", t, "{\"titulo\":\"\",\"preco\":0}")).andExpect(status().isBadRequest());

        mockMvc.perform(POST("/recompensas/" + id + "/resgatar", t, "{}")).andExpect(status().isBadRequest());

        int missao = criarMissao(t, "Missão", hoje, 3);
        mockMvc.perform(POST("/missoes/" + missao + "/concluir", t, "{}")).andExpect(status().isOk());
        mockMvc.perform(POST("/recompensas/" + id + "/resgatar", t, "{}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.moedas").value(10));
        // gastar moedas não baixa o nível nem o XP
        mockMvc.perform(GET("/personagem", t)).andExpect(jsonPath("$.xp").value(30)).andExpect(jsonPath("$.moedas").value(10));
        mockMvc.perform(GET("/conquistas", t))
                .andExpect(jsonPath("$[?(@.conquistada==true)].titulo", hasItem("Mimo merecido")));
    }

    @Test
    @DisplayName("Admin gerencia o conteúdo (conquistas, mensagens, cenários) e o usuário enxerga")
    void adminConteudo() throws Exception {
        String admin = admin();
        String t = cadastrar("Maria Souza", "maria@email.com", "123456");

        // regra inválida → 400 dizendo o campo
        mockMvc.perform(POST("/admin/conquistas", admin, "{\"titulo\":\"X\",\"descricao\":\"Y\",\"regra\":\"VOAR:3\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.regra").exists());
        mockMvc.perform(POST("/admin/conquistas", admin, "{\"titulo\":\"Maratonista\",\"descricao\":\"Conclua 2 missões\",\"regra\":\"MISSOES:2\"}"))
                .andExpect(status().isCreated());
        mockMvc.perform(GET("/conquistas", t)).andExpect(jsonPath("$", hasSize(7)));

        MvcResult m = mockMvc.perform(POST("/admin/mensagens", admin, "{\"texto\":\"Boa, {n}!\",\"gatilho\":\"MISSAO\",\"ativa\":true}"))
                .andExpect(status().isCreated()).andReturn();
        Integer msgId = ler(m, "$.id");
        mockMvc.perform(PUT("/admin/mensagens/" + msgId, admin, "{\"texto\":\"Boa!\",\"gatilho\":\"PASSO\",\"ativa\":false}"))
                .andExpect(jsonPath("$.ativa").value(false));
        mockMvc.perform(DELETE("/admin/mensagens/" + msgId, admin)).andExpect(status().isNoContent());
        mockMvc.perform(DELETE("/admin/mensagens/" + msgId, admin)).andExpect(status().isNotFound());

        // cenário novo aparece para o usuário; ao escolher e depois o admin apagar, o usuário fica sem cenário
        mockMvc.perform(GET("/cenarios", t)).andExpect(jsonPath("$", hasSize(4)));
        MvcResult c = mockMvc.perform(POST("/admin/cenarios", admin,
                        "{\"nome\":\"Praia\",\"arquivo\":\"https://exemplo.com/praia.jpg\",\"credito\":\"Foto de Fulano (Unsplash)\",\"ativa\":true}"))
                .andExpect(status().isCreated()).andReturn();
        Integer cenario = ler(c, "$.id");
        mockMvc.perform(GET("/cenarios", t)).andExpect(jsonPath("$", hasSize(5)));
        mockMvc.perform(PUT("/personagem/cenario", t, "{\"cenarioId\":" + cenario + "}")).andExpect(status().isNoContent());
        mockMvc.perform(GET("/auth/me", t)).andExpect(jsonPath("$.cenarioId").value(cenario));
        mockMvc.perform(DELETE("/admin/cenarios/" + cenario, admin)).andExpect(status().isNoContent());
        mockMvc.perform(GET("/auth/me", t)).andExpect(jsonPath("$.cenarioId").value(nullValue()));

        mockMvc.perform(GET("/admin/estatisticas", admin))
                .andExpect(jsonPath("$.usuarios").value(7)).andExpect(jsonPath("$.missoesConcluidas").value(0));
    }

    @Test
    @DisplayName("Personagem: nome, foto e imagem de fundo própria")
    void personagem() throws Exception {
        String t = cadastrar("Maria Souza", "maria@email.com", "123456");
        mockMvc.perform(PUT("/personagem", t, "{\"nome\":\"Lyra\",\"foto\":\"data:image/png;base64,AAAA\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.nome").value("Lyra"))
                .andExpect(jsonPath("$.foto").value("data:image/png;base64,AAAA"));
        mockMvc.perform(PUT("/personagem", t, "{\"nome\":\"\"}")).andExpect(status().isBadRequest());
        mockMvc.perform(PUT("/personagem/fundo", t, "{\"fundo\":\"data:image/jpeg;base64,BBBB\"}"))
                .andExpect(jsonPath("$.fundoPersonalizado").value("data:image/jpeg;base64,BBBB"));
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/personagem/fundo")
                        .header("Authorization", t))
                .andExpect(jsonPath("$.fundoPersonalizado").value(nullValue()));
    }
}
