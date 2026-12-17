package br.edu.ifba.prg04.backend.cenario.controller;

import br.edu.ifba.prg04.backend.cenario.dto.CenarioDto;
import br.edu.ifba.prg04.backend.cenario.service.CenarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Cenários ativos que o usuário pode escolher. */
@RestController
@RequestMapping(path = "/cenarios", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class CenarioController {

    private final CenarioService cenarioService;

    @GetMapping
    public ResponseEntity<List<CenarioDto>> listar() {
        return ResponseEntity.ok(cenarioService.listarAtivos());
    }
}
