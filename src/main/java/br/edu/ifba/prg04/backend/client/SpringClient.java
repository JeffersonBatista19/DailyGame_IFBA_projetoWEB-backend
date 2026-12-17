package br.edu.ifba.prg04.backend.client;

import br.edu.ifba.prg04.backend.usuario.dto.UsuarioPostRequestDto;
import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.util.Map;

/**
 * Cliente da nossa própria API, usando o WebClient.
 *
 * Como rodar:
 *   1. Subir a aplicação (Prg04BackendApplication)
 *   2. Rodar o main desta classe e olhar o console
 *
 * @author Jefferson Batista
 */
// Aula 22: criei o SpringClient para consumir a API de usuários com o WebClient.
@Slf4j
public class SpringClient {

    public static void main(String[] args) {
        // Aula 22: deixo o log só em INFO, senão o console enche de mensagens internas
        ((Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME)).setLevel(Level.INFO);

        // Projeto: a API agora exige login, então entro como administrador antes de consumir.
        WebClient webClient = entrar("http://localhost:8080", "admin@rotina.com", "admin123");

        // Aula 22: 1) GET paginado
        log.info("GET /findall -> {}", listarUsuarios(webClient, 0, 3));

        // Aula 22: 2) POST de um usuário novo
        UsuarioPostRequestDto novoUsuario = new UsuarioPostRequestDto();
        novoUsuario.setNome("Joao");
        novoUsuario.setEmail("joao@gmail.com");
        novoUsuario.setSenha("123456");

        try {
            log.info("POST /save -> {}", cadastrarUsuario(webClient, novoUsuario));
        } catch (WebClientResponseException e) {
            // Ao rodar pela segunda vez o e-mail já existe, e a API responde 400
            log.warn("POST /save falhou ({}): {}", e.getStatusCode(), e.getResponseBodyAsString());
        }
    }

    // Projeto: faz o login (POST /auth/login) e devolve um WebClient que já manda o token em todas as chamadas
    static WebClient entrar(String urlBase, String email, String senha) {
        Map<?, ?> resposta = WebClient.create(urlBase).post()
                .uri("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("email", email, "senha", senha))
                .retrieve()
                .bodyToMono(Map.class)
                .block();
        return criarWebClient(urlBase + "/usuarios").mutate()
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + resposta.get("token"))
                .build();
    }

    // Aula 22: configuro o WebClient com o builder, passando a URL base da API
    static WebClient criarWebClient(String urlBase) {
        return WebClient.builder()
                .baseUrl(urlBase)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    // Aula 22: GET síncrono -> retrieve() envia, bodyToMono converte e block() espera a resposta
    static String listarUsuarios(WebClient webClient, int pagina, int tamanho) {
        return webClient.get()
                .uri("/findall?page={pagina}&size={tamanho}", pagina, tamanho)
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }

    // Aula 22: POST enviando o UsuarioPostRequestDto no corpo da requisição
    static String cadastrarUsuario(WebClient webClient, UsuarioPostRequestDto usuario) {
        return webClient.post()
                .uri("/save")
                .body(Mono.just(usuario), UsuarioPostRequestDto.class)
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }
}
