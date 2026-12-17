package br.edu.ifba.prg04.backend.infrastructure.config;

import br.edu.ifba.prg04.backend.infrastructure.security.AuthInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Projeto: liga o AuthInterceptor em todas as rotas, menos as públicas
 * (login, cadastro, console do H2 e a página de erro).
 */
@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/auth/login", "/auth/register", "/h2-console/**", "/error");
    }
}
