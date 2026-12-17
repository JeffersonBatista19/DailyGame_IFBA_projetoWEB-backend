package br.edu.ifba.prg04.backend.personagem.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PersonagemRequestDto(
        @NotBlank(message = "O nome do personagem é obrigatório!")
        @Size(max = 24, message = "O nome pode ter no máximo 24 caracteres!") String nome,
        @Size(max = 700000, message = "A foto é grande demais!") String foto) {
}
