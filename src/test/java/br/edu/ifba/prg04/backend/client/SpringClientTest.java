package br.edu.ifba.prg04.backend.client;

import br.edu.ifba.prg04.backend.usuario.dto.UsuarioPostRequestDto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.web.reactive.function.client.WebClient;

import static org.assertj.core.api.Assertions.assertThat;

// Aula 22: teste do SpringClient. Sobe a API numa porta aleatória e consome de verdade.
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext
class SpringClientTest {

    @LocalServerPort
    private int porta;

    @Test
    @DisplayName("WebClient consome o GET paginado e o POST da própria API")
    void consomeGetEPost() {
        WebClient webClient = SpringClient.entrar("http://localhost:" + porta, "admin@rotina.com", "admin123");

        assertThat(SpringClient.listarUsuarios(webClient, 0, 3))
                .contains("\"content\"", "Ana Souza", "\"totalElements\":6")
                .doesNotContain("Diego Alves");

        UsuarioPostRequestDto novo = new UsuarioPostRequestDto("Joao", "joao@gmail.com", "123456", null, null);

        assertThat(SpringClient.cadastrarUsuario(webClient, novo))
                .contains("joao@gmail.com")
                .doesNotContain("123456");
    }
}
