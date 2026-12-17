package br.edu.ifba.prg04.backend.dia.dto;

import br.edu.ifba.prg04.backend.dia.entity.Modo;
import jakarta.validation.constraints.NotNull;

public record ModoRequestDto(@NotNull(message = "Escolha um modo!") Modo modo) {
}
