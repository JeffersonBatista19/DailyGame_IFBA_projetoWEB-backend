package br.edu.ifba.prg04.backend.auth;

import br.edu.ifba.prg04.backend.ApiTestBase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Projeto: login, cadastro, senha criptografada e a trava de admin. */
class AuthEAdminTest extends ApiTestBase {

    @Test
    @DisplayName("Sem token → 401")
    void semTokenRetorna401() throws Exception {
        mockMvc.perform(get("/missoes")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/usuarios/findall")).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Login com senha errada → 401, e com a certa → 200 + token e perfil sem senha")
    void login() throws Exception {
        mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@rotina.com\",\"senha\":\"errada\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensagem").value("E-mail ou senha inválidos."));

        mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"ADMIN@rotina.com\",\"senha\":\"admin123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.perfil.papel").value("ADMIN"))
                .andExpect(jsonPath("$.perfil.personagem.nivel").value(1))
                .andExpect(jsonPath("$.perfil.senha").doesNotExist());
    }

    @Test
    @DisplayName("Cadastro cria usuário comum com personagem, e e-mail repetido → 400")
    void cadastro() throws Exception {
        String token = cadastrar("Maria Souza", "maria@email.com", "123456");

        mockMvc.perform(GET("/auth/me", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.papel").value("USER"))
                .andExpect(jsonPath("$.personagem.nome").value("Maria"));
        mockMvc.perform(GET("/categorias", token)).andExpect(jsonPath("$", hasSize(4)));

        mockMvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Outra\",\"email\":\"maria@email.com\",\"senha\":\"123456\"}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Ab\",\"email\":\"x\",\"senha\":\"1\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields").value("email, nome, senha"));
    }

    @Test
    @DisplayName("Usuário comum não entra na área do admin → 403")
    void usuarioComumNaoEntraNoAdmin() throws Exception {
        String token = cadastrar("Maria Souza", "maria@email.com", "123456");
        mockMvc.perform(GET("/usuarios/findall", token)).andExpect(status().isForbidden());
        mockMvc.perform(GET("/admin/estatisticas", token)).andExpect(status().isForbidden());
        mockMvc.perform(DELETE("/usuarios/delete/1", token)).andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Conta inativa não consegue entrar → 403")
    void contaInativa() throws Exception {
        mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"carla.dias@email.com\",\"senha\":\"senha123\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Admin: o painel de usuários busca, desativa e exclui, mas não a si mesmo")
    void adminGerenciaUsuarios() throws Exception {
        String admin = admin();
        mockMvc.perform(GET("/usuarios/findall?busca=ana", admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].email").value("ana.souza@email.com"))
                .andExpect(jsonPath("$.content[0].papel").value("USER"));

        // desativar a Ana → ela não entra mais
        mockMvc.perform(PUT("/usuarios/update", admin,
                        "{\"id\":1,\"nome\":\"Ana Souza\",\"email\":\"ana.souza@email.com\",\"status\":\"Inativo\"}"))
                .andExpect(status().isNoContent());
        mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"ana.souza@email.com\",\"senha\":\"senha123\"}"))
                .andExpect(status().isForbidden());

        // o admin (id 6) não pode se excluir nem se rebaixar
        mockMvc.perform(DELETE("/usuarios/delete/6", admin)).andExpect(status().isBadRequest());
        mockMvc.perform(PUT("/usuarios/update", admin,
                        "{\"id\":6,\"nome\":\"Administrador\",\"email\":\"admin@rotina.com\",\"papel\":\"USER\"}"))
                .andExpect(status().isBadRequest());

        // excluir o Bruno apaga o usuário e os dados dele (personagem, categorias)
        mockMvc.perform(DELETE("/usuarios/delete/2", admin)).andExpect(status().isNoContent());
        mockMvc.perform(GET("/usuarios/findbyid/2", admin)).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Admin: promover outro usuário a ADMIN e a senha continua criptografada")
    void promoverAdmin() throws Exception {
        String admin = admin();
        mockMvc.perform(PUT("/usuarios/update", admin,
                        "{\"id\":4,\"nome\":\"Diego Alves\",\"email\":\"diego.alves@email.com\",\"papel\":\"ADMIN\"}"))
                .andExpect(status().isNoContent());
        String diego = entrar("diego.alves@email.com", "senha123");
        mockMvc.perform(GET("/admin/estatisticas", diego)).andExpect(status().isOk());
    }
}
