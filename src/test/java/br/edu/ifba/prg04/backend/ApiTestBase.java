package br.edu.ifba.prg04.backend;

import com.jayway.jsonpath.JsonPath;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Projeto: base dos testes da API. Sobe a aplicação inteira (com banco H2) a cada teste
 * e oferece atalhos para entrar (login) e mandar requisições já com o token.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public abstract class ApiTestBase {

    @Autowired
    protected MockMvc mockMvc;

    /** Faz login e devolve o cabeçalho pronto: "Bearer ...". */
    protected String entrar(String email, String senha) throws Exception {
        MvcResult r = mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"senha\":\"" + senha + "\"}"))
                .andExpect(status().isOk()).andReturn();
        return "Bearer " + JsonPath.read(r.getResponse().getContentAsString(), "$.token");
    }

    protected String admin() throws Exception {
        return entrar("admin@rotina.com", "admin123");
    }

    /** Cadastra pelo site (POST /auth/register) e devolve o cabeçalho de quem acabou de entrar. */
    protected String cadastrar(String nome, String email, String senha) throws Exception {
        MvcResult r = mockMvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"" + nome + "\",\"email\":\"" + email + "\",\"senha\":\"" + senha + "\"}"))
                .andExpect(status().isCreated()).andReturn();
        return "Bearer " + JsonPath.read(r.getResponse().getContentAsString(), "$.token");
    }

    protected MockHttpServletRequestBuilder GET(String url, String token) {
        return get(url).header("Authorization", token);
    }

    protected MockHttpServletRequestBuilder POST(String url, String token, String json) {
        return post(url).header("Authorization", token).contentType(MediaType.APPLICATION_JSON).content(json);
    }

    protected MockHttpServletRequestBuilder PUT(String url, String token, String json) {
        return put(url).header("Authorization", token).contentType(MediaType.APPLICATION_JSON).content(json);
    }

    protected MockHttpServletRequestBuilder DELETE(String url, String token) {
        return delete(url).header("Authorization", token);
    }

    /** Lê um valor do JSON da resposta (ex.: um id criado). */
    protected <T> T ler(MvcResult r, String caminho) throws Exception {
        return JsonPath.read(r.getResponse().getContentAsString(), caminho);
    }
}
