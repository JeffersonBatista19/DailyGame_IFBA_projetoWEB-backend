package br.edu.ifba.prg04.backend.missao.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public record MissaoRequestDto(
        @NotBlank(message = "O título é obrigatório!")
        @Size(max = 120, message = "O título pode ter no máximo 120 caracteres!") String titulo,
        Long categoriaId,
        LocalDate prazo,
        @Min(value = 0, message = "O impacto vai de 0 a 3!")
        @Max(value = 3, message = "O impacto vai de 0 a 3!") Integer impacto,
        List<@NotBlank(message = "O passo não pode ser vazio!")
             @Size(max = 120, message = "O passo pode ter no máximo 120 caracteres!") String> passos) {
}
