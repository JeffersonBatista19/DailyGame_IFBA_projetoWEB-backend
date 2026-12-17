package br.edu.ifba.prg04.backend.chefe.controller;

import br.edu.ifba.prg04.backend.chefe.dto.ChefeDto;
import br.edu.ifba.prg04.backend.chefe.dto.ChefeRequestDto;
import br.edu.ifba.prg04.backend.chefe.service.ChefeService;
import br.edu.ifba.prg04.backend.usuario.entity.Usuario;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Chefe da semana: ver, personalizar (nome e meta) e enfrentar quando a pessoa quiser. */
@RestController
@RequestMapping(path = "/chefe", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class ChefeController {

    private final ChefeService chefeService;

    @GetMapping
    public ResponseEntity<ChefeDto> atual(@RequestAttribute("usuario") Usuario usuario) {
        return ResponseEntity.ok(chefeService.atual(usuario));
    }

    @PutMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ChefeDto> atualizar(@RequestAttribute("usuario") Usuario usuario,
                                              @RequestBody @Valid ChefeRequestDto dto) {
        return ResponseEntity.ok(chefeService.atualizar(usuario, dto));
    }

    @PostMapping("/enfrentar")
    public ResponseEntity<ChefeDto> enfrentar(@RequestAttribute("usuario") Usuario usuario) {
        return ResponseEntity.ok(chefeService.enfrentar(usuario));
    }
}
