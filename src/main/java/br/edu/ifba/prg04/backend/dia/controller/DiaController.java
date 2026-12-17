package br.edu.ifba.prg04.backend.dia.controller;

import br.edu.ifba.prg04.backend.dia.dto.DescansoRequestDto;
import br.edu.ifba.prg04.backend.dia.dto.ModoRequestDto;
import br.edu.ifba.prg04.backend.dia.dto.RegistroDiaDto;
import br.edu.ifba.prg04.backend.dia.service.DiaService;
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

/** O dia de hoje: pergunta "como você está?", modos e acampamento. */
@RestController
@RequestMapping(path = "/dia", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class DiaController {

    private final DiaService diaService;

    @GetMapping
    public ResponseEntity<RegistroDiaDto> hoje(@RequestAttribute("usuario") Usuario usuario) {
        return ResponseEntity.ok(diaService.hoje(usuario));
    }

    @PutMapping(path = "/modo", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<RegistroDiaDto> definirModo(@RequestAttribute("usuario") Usuario usuario,
                                                      @RequestBody @Valid ModoRequestDto dto) {
        return ResponseEntity.ok(diaService.definirModo(usuario, dto.modo()));
    }

    @PostMapping(path = "/descansar", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<RegistroDiaDto> descansar(@RequestAttribute("usuario") Usuario usuario,
                                                    @RequestBody @Valid DescansoRequestDto dto) {
        return ResponseEntity.ok(diaService.descansar(usuario, dto.tipo()));
    }
}
