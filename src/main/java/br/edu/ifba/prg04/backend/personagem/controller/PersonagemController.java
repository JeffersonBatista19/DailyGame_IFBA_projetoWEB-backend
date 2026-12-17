package br.edu.ifba.prg04.backend.personagem.controller;

import br.edu.ifba.prg04.backend.personagem.dto.CenarioEscolhaDto;
import br.edu.ifba.prg04.backend.personagem.dto.FundoRequestDto;
import br.edu.ifba.prg04.backend.personagem.dto.PersonagemDto;
import br.edu.ifba.prg04.backend.personagem.dto.PersonagemRequestDto;
import br.edu.ifba.prg04.backend.personagem.service.PersonagemService;
import br.edu.ifba.prg04.backend.usuario.entity.Usuario;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Perfil do personagem: nome, foto, fundo e cenário. */
@RestController
@RequestMapping(path = "/personagem", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class PersonagemController {

    private final PersonagemService personagemService;

    @GetMapping
    public ResponseEntity<PersonagemDto> buscar(@RequestAttribute("usuario") Usuario usuario) {
        return ResponseEntity.ok(PersonagemDto.de(personagemService.buscar(usuario)));
    }

    @PutMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PersonagemDto> atualizar(@RequestAttribute("usuario") Usuario usuario,
                                                   @RequestBody @Valid PersonagemRequestDto dto) {
        return ResponseEntity.ok(PersonagemDto.de(personagemService.atualizar(usuario, dto.nome(), dto.foto())));
    }

    @PutMapping(path = "/fundo", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PersonagemDto> definirFundo(@RequestAttribute("usuario") Usuario usuario,
                                                      @RequestBody @Valid FundoRequestDto dto) {
        return ResponseEntity.ok(PersonagemDto.de(personagemService.definirFundo(usuario, dto.fundo())));
    }

    @DeleteMapping(path = "/fundo")
    public ResponseEntity<PersonagemDto> removerFundo(@RequestAttribute("usuario") Usuario usuario) {
        return ResponseEntity.ok(PersonagemDto.de(personagemService.removerFundo(usuario)));
    }

    @PutMapping(path = "/cenario", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> escolherCenario(@RequestAttribute("usuario") Usuario usuario,
                                                @RequestBody CenarioEscolhaDto dto) {
        personagemService.escolherCenario(usuario, dto.cenarioId());
        return ResponseEntity.noContent().build();
    }
}
