package br.edu.ifba.prg04.backend.chefe.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChefeRequestDto(
        @NotBlank(message = "O nome do chefe é obrigatório!")
        @Size(max = 40, message = "O nome pode ter no máximo 40 caracteres!") String nome,
        @Min(value = 1, message = "A meta mínima é 1!")
        @Max(value = 50, message = "A meta máxima é 50!") int meta) {
}
