package br.edu.ifba.prg04.backend.categoria.controller;

import br.edu.ifba.prg04.backend.categoria.dto.CategoriaDto;
import br.edu.ifba.prg04.backend.categoria.service.CategoriaService;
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
@RequestMapping(path = "/categorias", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class CategoriaController {

    private final CategoriaService categoriaService;

    @GetMapping
    public ResponseEntity<List<CategoriaDto>> listar(@RequestAttribute("usuario") Usuario usuario) {
        return ResponseEntity.ok(categoriaService.listar(usuario));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CategoriaDto> criar(@RequestAttribute("usuario") Usuario usuario,
                                              @RequestBody @Valid CategoriaDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoriaService.criar(usuario, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@RequestAttribute("usuario") Usuario usuario, @PathVariable Long id) {
        categoriaService.excluir(usuario, id);
        return ResponseEntity.noContent().build();
    }
}
