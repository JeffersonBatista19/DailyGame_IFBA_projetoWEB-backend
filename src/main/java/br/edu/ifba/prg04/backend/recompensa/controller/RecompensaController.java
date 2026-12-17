package br.edu.ifba.prg04.backend.recompensa.controller;

import br.edu.ifba.prg04.backend.recompensa.dto.RecompensaDto;
import br.edu.ifba.prg04.backend.recompensa.dto.ResgateRespostaDto;
import br.edu.ifba.prg04.backend.recompensa.service.RecompensaService;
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
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(path = "/recompensas", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class RecompensaController {

    private final RecompensaService recompensaService;

    @GetMapping
    public ResponseEntity<List<RecompensaDto>> listar(@RequestAttribute("usuario") Usuario usuario) {
        return ResponseEntity.ok(recompensaService.listar(usuario));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<RecompensaDto> criar(@RequestAttribute("usuario") Usuario usuario,
                                               @RequestBody @Valid RecompensaDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(recompensaService.criar(usuario, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@RequestAttribute("usuario") Usuario usuario, @PathVariable Long id) {
        recompensaService.excluir(usuario, id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/resgatar")
    public ResponseEntity<ResgateRespostaDto> resgatar(@RequestAttribute("usuario") Usuario usuario,
                                                       @PathVariable Long id) {
        return ResponseEntity.ok(recompensaService.resgatar(usuario, id));
    }
}
