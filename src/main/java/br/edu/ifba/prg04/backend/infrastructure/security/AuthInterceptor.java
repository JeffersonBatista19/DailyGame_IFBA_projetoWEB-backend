package br.edu.ifba.prg04.backend.infrastructure.security;

import br.edu.ifba.prg04.backend.infrastructure.exception.ForbiddenException;
import br.edu.ifba.prg04.backend.infrastructure.exception.UnauthorizedException;
import br.edu.ifba.prg04.backend.usuario.dao.UsuarioIDao;
import br.edu.ifba.prg04.backend.usuario.entity.Papel;
import br.edu.ifba.prg04.backend.usuario.entity.Usuario;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Interceptador: roda ANTES de cada requisição chegar no controller.
 *
 * Projeto: aqui fica a "trava" da API, no back-end (esconder botão no front não basta).
 *  1. sem token válido           → 401 (faça login)
 *  2. conta inativa              → 403
 *  3. área /admin e /usuarios    → só ADMIN, senão 403
 * Se estiver tudo certo, deixa o usuário logado na requisição (atributo "usuario").
 */
@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private final TokenService tokenService;
    private final UsuarioIDao usuarioDao;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // O navegador faz uma pergunta prévia (OPTIONS) por causa do CORS; ela não leva token.
        if ("OPTIONS".equals(request.getMethod())) {
            return true;
        }

        String cabecalho = request.getHeader("Authorization");
        if (cabecalho == null || !cabecalho.startsWith("Bearer ")) {
            throw new UnauthorizedException("Faça login para continuar.");
        }

        Long usuarioId = tokenService.buscar(cabecalho.substring(7))
                .orElseThrow(() -> new UnauthorizedException("Sessão expirada. Faça login novamente."));
        Usuario usuario = usuarioDao.findById(usuarioId)
                .orElseThrow(() -> new UnauthorizedException("Usuário não encontrado."));

        if ("Inativo".equals(usuario.getStatus())) {
            throw new ForbiddenException("Conta inativa. Fale com o administrador.");
        }

        String caminho = request.getRequestURI();
        boolean areaAdmin = caminho.startsWith("/admin") || caminho.startsWith("/usuarios");
        if (areaAdmin && usuario.getPapel() != Papel.ADMIN) {
            throw new ForbiddenException("Apenas administradores podem acessar esta área.");
        }

        request.setAttribute("usuario", usuario);
        return true;
    }
}
