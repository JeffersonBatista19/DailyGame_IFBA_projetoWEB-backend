package br.edu.ifba.prg04.backend.usuario.controller;

import br.edu.ifba.prg04.backend.infrastructure.exception.BusinessException;
import br.edu.ifba.prg04.backend.infrastructure.mapper.ObjectMapperUtil;
import br.edu.ifba.prg04.backend.usuario.dto.UsuarioGetResponseDto;
import br.edu.ifba.prg04.backend.usuario.dto.UsuarioPostRequestDto;
import br.edu.ifba.prg04.backend.usuario.dto.UsuarioPutRequestDto;
import br.edu.ifba.prg04.backend.usuario.entity.Papel;
import br.edu.ifba.prg04.backend.usuario.entity.Usuario;
import br.edu.ifba.prg04.backend.usuario.service.UsuarioIService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * CONTROLLER — UsuarioController (API de usuários)
 *
 *   GET    /usuarios/findall          → lista paginada (busca opcional) → 200 OK | 400
 *   GET    /usuarios/findbyid/{id}    → busca por id            → 200 OK  | 404 Not Found
 *   POST   /usuarios/save             → cadastra                → 201 Created | 400 Bad Request
 *   PUT    /usuarios/update           → atualiza (id no corpo)  → 204 No Content | 400 | 404
 *   DELETE /usuarios/delete/{id}      → remove                  → 204 No Content | 404 Not Found
 *
 * Projeto: esta é a área do ADMIN. O AuthInterceptor só deixa entrar quem tem papel ADMIN
 * (usuário comum recebe 403). Os erros (400/404) são tratados no ApiExceptionHandler.
 *
 * @author Jefferson Batista
 * Desde V1.0.1
 */
@RestController
@RequestMapping(path = "/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioIService usuarioService;

    // Aula 20: variável do tipo ObjectMapperUtil, usada para converter Entidade <-> DTO.
    private final ObjectMapperUtil objectMapperUtil;

    // Aula 22: o Pageable traz page, size e sort da URL. Sem ordenação, ordeno pelo id.
    // Projeto: o parâmetro "busca" filtra por nome ou e-mail.
    @GetMapping(path = "/findall", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findAll(@RequestParam(required = false) String busca,
                                     @PageableDefault(sort = "id") Pageable pageable) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(usuarioService.findAll(busca, pageable)
                        .map(usuario -> objectMapperUtil.map(usuario, UsuarioGetResponseDto.class)));
    }

    @GetMapping(path = "/findbyid/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findById(@PathVariable("id") Long id) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(usuarioService.findById(id), UsuarioGetResponseDto.class));
    }

    // Aula 21: @Valid faz o Spring validar o DTO antes de entrar no método (se falhar → 400).
    @PostMapping(path = "/save",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> save(@RequestBody @Valid UsuarioPostRequestDto usuarioPostRequestDto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(objectMapperUtil.map(usuarioService.save(
                        objectMapperUtil.map(usuarioPostRequestDto, Usuario.class)),
                        UsuarioGetResponseDto.class));
    }

    // Aula 19: "/update" com o id dentro do JSON, retornando 204 (NO_CONTENT).
    @PutMapping(path = "/update",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> update(@RequestBody @Valid UsuarioPutRequestDto usuarioPutRequestDto,
                                       @RequestAttribute("usuario") Usuario logado) {
        // Projeto: o admin não pode tirar o próprio acesso (mudar o próprio papel ou desativar a conta).
        if (logado.getId().equals(usuarioPutRequestDto.getId())
                && (usuarioPutRequestDto.getPapel() == Papel.USER || "Inativo".equals(usuarioPutRequestDto.getStatus()))) {
            throw new BusinessException("Você não pode tirar o próprio acesso de administrador.");
        }
        usuarioService.update(objectMapperUtil.map(usuarioPutRequestDto, Usuario.class));
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @DeleteMapping(path = "/delete/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> delete(@PathVariable("id") Long id, @RequestAttribute("usuario") Usuario logado) {
        if (logado.getId().equals(id)) {
            throw new BusinessException("Você não pode excluir a própria conta.");
        }
        usuarioService.delete(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
