package br.edu.ifba.prg04.backend.usuario.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes de validação dos endpoints do UsuarioController.
 *
 * Cada teste faz uma requisição HTTP "de mentira" (MockMvc) contra a API real
 * e confere se o código de resposta (200, 201, 204, 400, 404) está correto.
 *
 * O banco H2 começa com os 5 usuários do data.sql (ids 1 a 5).
 * @DirtiesContext recria a aplicação (e o banco) antes de cada teste,
 * para um teste não interferir no outro.
 *
 * Para rodar: botão direito nesta classe → Run 'UsuarioControllerTest'
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class UsuarioControllerTest {

    // Aula 19: testes que fiz para validar cada endpoint com o código de resposta certo.
    // Aula 20: atualizei para conferir que as respostas são DTOs (sem id e sem senha)
    // e que os erros vêm no formato padrão do ApiExceptionHandler.

    @Autowired
    private MockMvc mockMvc;

    // Projeto: esta é a área do ADMIN, então todo teste entra como administrador primeiro.
    private String token;

    @BeforeEach
    void entrarComoAdmin() throws Exception {
        String resposta = mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@rotina.com\",\"senha\":\"admin123\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        token = "Bearer " + JsonPath.read(resposta, "$.token");
    }

    // ------------------------------------------------------------ GET

    @Test
    @DisplayName("GET /usuarios/findall → 200 OK com os 6 usuários iniciais")
    void findAllRetorna200() throws Exception {
        mockMvc.perform(get("/usuarios/findall").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content", hasSize(6)))
                .andExpect(jsonPath("$.content[0].nome").value("Ana Souza"))
                // Aula 20: o UsuarioGetResponseDto não tem id nem senha
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].senha").doesNotExist());
    }

    @Test
    @DisplayName("GET /usuarios/findall?page=1&size=2 → 200 com a segunda página")
    void findAllPaginadoRetorna200() throws Exception {
        // Aula 22: 5 usuários de 2 em 2 = 3 páginas; a segunda tem Carla e Diego
        mockMvc.perform(get("/usuarios/findall?page=1&size=2").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].nome").value("Carla Dias"))
                .andExpect(jsonPath("$.content[1].nome").value("Diego Alves"))
                .andExpect(jsonPath("$.number").value(1))
                .andExpect(jsonPath("$.totalElements").value(6))
                .andExpect(jsonPath("$.totalPages").value(3));
    }

    @Test
    @DisplayName("GET /usuarios/findall?sort=nome,desc → 200 ordenado")
    void findAllOrdenadoRetorna200() throws Exception {
        mockMvc.perform(get("/usuarios/findall?sort=nome,desc").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].nome").value("Elaine Rocha"));
    }

    @Test
    @DisplayName("GET /usuarios/findall?sort=abc → 400 Bad Request")
    void findAllOrdenacaoInvalidaRetorna400() throws Exception {
        mockMvc.perform(get("/usuarios/findall?sort=abc").header("Authorization", token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Não é possível ordenar pelo campo 'abc'."));
    }

    @Test
    @DisplayName("GET /usuarios/findbyid/1 → 200 OK")
    void findByIdExistenteRetorna200() throws Exception {
        mockMvc.perform(get("/usuarios/findbyid/1").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Ana Souza"))
                .andExpect(jsonPath("$.email").value("ana.souza@email.com"))
                .andExpect(jsonPath("$.senha").doesNotExist());
    }

    @Test
    @DisplayName("GET /usuarios/findbyid/99 → 404 Not Found")
    void findByIdInexistenteRetorna404() throws Exception {
        // Aula 20: o erro vem no formato padrão do ErrorResponse
        mockMvc.perform(get("/usuarios/findbyid/99").header("Authorization", token))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.erro").value("Not Found"))
                .andExpect(jsonPath("$.mensagem").value("Usuário com id=99 não encontrado."))
                .andExpect(jsonPath("$.stacktrace").doesNotExist());
    }

    // ----------------------------------------------------------- POST

    @Test
    @DisplayName("POST /usuarios/save → 201 Created")
    void saveRetorna201() throws Exception {
        String json = """
                { "nome": "João Silva", "email": "joao@email.com", "senha": "123456" }
                """;
        mockMvc.perform(post("/usuarios/save").header("Authorization", token).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("João Silva"))
                .andExpect(jsonPath("$.status").value("Ativo"))
                // Aula 20: a resposta é um UsuarioGetResponseDto (sem id e sem senha)
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.senha").doesNotExist());

        mockMvc.perform(get("/usuarios/findall").header("Authorization", token))
                .andExpect(jsonPath("$.content", hasSize(7)));
    }

    @Test
    @DisplayName("POST /usuarios/save sem senha → 400 com o campo que falhou")
    void saveSemSenhaRetorna400() throws Exception {
        // Aula 21: agora quem barra é o @Valid, e a resposta diz qual campo falhou e por quê
        String json = """
                { "nome": "Sem Senha", "email": "semsenha@email.com" }
                """;
        mockMvc.perform(post("/usuarios/save").header("Authorization", token).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Bad Request Exception, Campos Fields"))
                .andExpect(jsonPath("$.fields").value("senha"))
                .andExpect(jsonPath("$.errors.senha").value("A senha é obrigatória!"));
    }

    @Test
    @DisplayName("POST /usuarios/save com vários campos inválidos → 400 listando todos")
    void saveVariosCamposInvalidosRetorna400() throws Exception {
        // Aula 21: e-mail sem @, senha curta e status que não existe
        String json = """
                { "nome": "Ana", "email": "email-errado", "senha": "123", "status": "Banido" }
                """;
        mockMvc.perform(post("/usuarios/save").header("Authorization", token).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields").value("email, senha, status"))
                .andExpect(jsonPath("$.errors.email").value("E-mail inválido!"))
                .andExpect(jsonPath("$.errors.senha").value("A senha precisa ter entre 6 e 50 caracteres!"))
                .andExpect(jsonPath("$.errors.status").value("O status deve ser Ativo, Inativo ou Pendente!"))
                .andExpect(jsonPath("$.developerMessage")
                        .value("org.springframework.web.bind.MethodArgumentNotValidException"));

        // E nada foi salvo: o service nem chegou a ser chamado
        mockMvc.perform(get("/usuarios/findall").header("Authorization", token))
                .andExpect(jsonPath("$.content", hasSize(6)));
    }

    @Test
    @DisplayName("POST /usuarios/save com JSON quebrado → 400 Bad Request")
    void saveJsonInvalidoRetorna400() throws Exception {
        mockMvc.perform(post("/usuarios/save").header("Authorization", token).contentType(MediaType.APPLICATION_JSON).content("{ nome: "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("JSON inválido no corpo da requisição."));
    }

    @Test
    @DisplayName("POST /usuarios/save com e-mail repetido → 400 Bad Request")
    void saveEmailRepetidoRetorna400() throws Exception {
        String json = """
                { "nome": "Outra Ana", "email": "ana.souza@email.com", "senha": "123456" }
                """;
        mockMvc.perform(post("/usuarios/save").header("Authorization", token).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest());
    }

    // ------------------------------------------------------------ PUT

    @Test
    @DisplayName("PUT /usuarios/update → 204 No Content e o registro muda de fato")
    void updateRetorna204() throws Exception {
        String json = """
                { "id": 2, "nome": "Bruno Lima Atualizado", "email": "bruno.novo@email.com", "status": "Inativo" }
                """;
        mockMvc.perform(put("/usuarios/update").header("Authorization", token).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        mockMvc.perform(get("/usuarios/findbyid/2").header("Authorization", token))
                .andExpect(jsonPath("$.nome").value("Bruno Lima Atualizado"))
                .andExpect(jsonPath("$.email").value("bruno.novo@email.com"))
                .andExpect(jsonPath("$.status").value("Inativo"));
    }

    @Test
    @DisplayName("PUT /usuarios/update com id inexistente → 404 Not Found")
    void updateInexistenteRetorna404() throws Exception {
        String json = """
                { "id": 99, "nome": "Ninguém", "email": "ninguem@email.com" }
                """;
        mockMvc.perform(put("/usuarios/update").header("Authorization", token).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("PUT /usuarios/update sem id → 400 Bad Request")
    void updateSemIdRetorna400() throws Exception {
        String json = """
                { "nome": "Sem Id", "email": "semid@email.com" }
                """;
        // Aula 21: o id obrigatório agora é o @NotNull do UsuarioPutRequestDto
        mockMvc.perform(put("/usuarios/update").header("Authorization", token).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.id").value("O id é obrigatório para atualizar!"));
    }

    // --------------------------------------------------------- DELETE

    @Test
    @DisplayName("DELETE /usuarios/delete/3 → 204 No Content e o usuário some")
    void deleteRetorna204() throws Exception {
        mockMvc.perform(delete("/usuarios/delete/3").header("Authorization", token))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/usuarios/findbyid/3").header("Authorization", token))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/usuarios/findall").header("Authorization", token))
                .andExpect(jsonPath("$.content", hasSize(5)));
    }

    @Test
    @DisplayName("DELETE /usuarios/delete/99 → 404 Not Found")
    void deleteInexistenteRetorna404() throws Exception {
        mockMvc.perform(delete("/usuarios/delete/99").header("Authorization", token))
                .andExpect(status().isNotFound());
    }
}
