package br.edu.ifba.prg04.backend.auth.controller;

import br.edu.ifba.prg04.backend.auth.dto.LoginRequestDto;
import br.edu.ifba.prg04.backend.auth.dto.LoginResponseDto;
import br.edu.ifba.prg04.backend.auth.dto.PerfilDto;
import br.edu.ifba.prg04.backend.auth.dto.RegistroRequestDto;
import br.edu.ifba.prg04.backend.auth.service.AuthService;
import br.edu.ifba.prg04.backend.usuario.entity.Usuario;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Login, cadastro e perfil.
 *
 *   POST /auth/login     → 200 + token       | 401 e-mail ou senha errados | 403 conta inativa
 *   POST /auth/register  → 201 + token       | 400 dados inválidos
 *   GET  /auth/me        → 200 + perfil
 *   POST /auth/logout    → 204
 */
// Projeto: o front-end guarda o token e manda em todas as requisições (Authorization: Bearer ...).
@RestController
@RequestMapping(path = "/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping(path = "/login", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<LoginResponseDto> login(@RequestBody @Valid LoginRequestDto dto) {
        return ResponseEntity.ok(authService.login(dto));
    }

    @PostMapping(path = "/register", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<LoginResponseDto> register(@RequestBody @Valid RegistroRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registrar(dto));
    }

    @GetMapping(path = "/me", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PerfilDto> me(@RequestAttribute("usuario") Usuario usuario) {
        return ResponseEntity.ok(authService.perfil(usuario.getId()));
    }

    @PostMapping(path = "/logout")
    public ResponseEntity<Void> logout(@RequestHeader("Authorization") String cabecalho) {
        authService.logout(cabecalho.replace("Bearer ", ""));
        return ResponseEntity.noContent().build();
    }
}
