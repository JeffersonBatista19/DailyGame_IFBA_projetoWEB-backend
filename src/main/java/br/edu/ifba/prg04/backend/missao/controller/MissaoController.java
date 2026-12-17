package br.edu.ifba.prg04.backend.missao.controller;

import br.edu.ifba.prg04.backend.missao.dto.ConclusaoRespostaDto;
import br.edu.ifba.prg04.backend.missao.dto.MissaoDto;
import br.edu.ifba.prg04.backend.missao.dto.MissaoRequestDto;
import br.edu.ifba.prg04.backend.missao.dto.TipoRequestDto;
import br.edu.ifba.prg04.backend.missao.service.MissaoService;
import br.edu.ifba.prg04.backend.usuario.entity.Usuario;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Missões do usuário logado (cada pessoa só vê as suas).
 *
 *   GET    /missoes                       → lista (o calendário usa o campo prazo)
 *   POST   /missoes                       → cria (com passos)           → 201
 *   DELETE /missoes/{id}                  → exclui                      → 204
 *   PUT    /missoes/{id}/tipo             → escolhe main ou side        → 200
 *   POST   /missoes/{id}/concluir         → conclui e ganha XP          → 200
 *   POST   /missoes/{id}/desfazer         → corrige um clique errado    → 204
 *   POST   /missoes/passos/{id}/concluir  → conclui um passo            → 200
 */
@RestController
@RequestMapping(path = "/missoes", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class MissaoController {

    private final MissaoService missaoService;

    @GetMapping
    public ResponseEntity<List<MissaoDto>> listar(@RequestAttribute("usuario") Usuario usuario) {
        return ResponseEntity.ok(missaoService.listar(usuario));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<MissaoDto> criar(@RequestAttribute("usuario") Usuario usuario,
                                           @RequestBody @Valid MissaoRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(missaoService.criar(usuario, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@RequestAttribute("usuario") Usuario usuario, @PathVariable Long id) {
        missaoService.excluir(usuario, id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping(path = "/{id}/tipo", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<MissaoDto> definirTipo(@RequestAttribute("usuario") Usuario usuario,
                                                 @PathVariable Long id, @RequestBody TipoRequestDto dto) {
        return ResponseEntity.ok(missaoService.definirTipo(usuario, id, dto.tipo()));
    }

    @PostMapping("/{id}/concluir")
    public ResponseEntity<ConclusaoRespostaDto> concluir(@RequestAttribute("usuario") Usuario usuario,
                                                         @PathVariable Long id) {
        return ResponseEntity.ok(missaoService.concluir(usuario, id));
    }

    @PostMapping("/{id}/desfazer")
    public ResponseEntity<Void> desfazer(@RequestAttribute("usuario") Usuario usuario, @PathVariable Long id) {
        missaoService.desfazer(usuario, id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/passos/{id}/concluir")
    public ResponseEntity<ConclusaoRespostaDto> concluirPasso(@RequestAttribute("usuario") Usuario usuario,
                                                              @PathVariable Long id) {
        return ResponseEntity.ok(missaoService.concluirPasso(usuario, id));
    }
}
