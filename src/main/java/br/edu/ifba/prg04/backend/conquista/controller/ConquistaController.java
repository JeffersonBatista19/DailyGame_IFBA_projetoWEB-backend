package br.edu.ifba.prg04.backend.conquista.controller;

import br.edu.ifba.prg04.backend.conquista.dto.ConquistaUsuarioDto;
import br.edu.ifba.prg04.backend.conquista.service.ConquistaService;
import br.edu.ifba.prg04.backend.usuario.entity.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Conquistas como o usuário vê (bloqueadas e desbloqueadas). */
@RestController
@RequestMapping(path = "/conquistas", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class ConquistaController {

    private final ConquistaService conquistaService;

    @GetMapping
    public ResponseEntity<List<ConquistaUsuarioDto>> listar(@RequestAttribute("usuario") Usuario usuario) {
        return ResponseEntity.ok(conquistaService.listar(usuario));
    }
}
