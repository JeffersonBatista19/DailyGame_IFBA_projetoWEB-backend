package br.edu.ifba.prg04.backend.infrastructure.security;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Guarda os tokens de login na memória: token → id do usuário.
 *
 * Projeto: login simples, só com o que vimos em aula. Quando a API reinicia,
 * os tokens se perdem e a pessoa precisa entrar de novo.
 */
@Component
public class TokenService {

    private final Map<String, Long> tokens = new ConcurrentHashMap<>();

    public String criar(Long usuarioId) {
        String token = UUID.randomUUID().toString();
        tokens.put(token, usuarioId);
        return token;
    }

    public Optional<Long> buscar(String token) {
        return Optional.ofNullable(tokens.get(token));
    }

    public void remover(String token) {
        tokens.remove(token);
    }
}
