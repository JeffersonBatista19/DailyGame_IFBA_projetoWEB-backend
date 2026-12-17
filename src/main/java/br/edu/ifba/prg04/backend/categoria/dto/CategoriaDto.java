package br.edu.ifba.prg04.backend.categoria.dto;

import br.edu.ifba.prg04.backend.categoria.entity.Categoria;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoriaDto(
        Long id,
        @NotBlank(message = "O nome da categoria é obrigatório!")
        @Size(max = 40, message = "O nome pode ter no máximo 40 caracteres!") String nome) {

    public static CategoriaDto de(Categoria c) {
        return new CategoriaDto(c.getId(), c.getNome());
    }
}
