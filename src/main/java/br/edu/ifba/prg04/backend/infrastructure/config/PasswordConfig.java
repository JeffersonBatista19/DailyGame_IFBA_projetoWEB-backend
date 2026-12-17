package br.edu.ifba.prg04.backend.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Projeto: o BCrypt transforma a senha em um código que não dá para desfazer.
 * Só o código é guardado no banco, então ninguém (nem o admin) vê a senha de verdade.
 */
@Configuration
public class PasswordConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
