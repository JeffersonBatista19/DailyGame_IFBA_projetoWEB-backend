package br.edu.ifba.prg04.backend.dia.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record DescansoRequestDto(
        @NotBlank(message = "Informe o tipo de descanso!")
        @Pattern(regexp = "dormir|agua|pausa", message = "Descanso inválido!") String tipo) {
}
