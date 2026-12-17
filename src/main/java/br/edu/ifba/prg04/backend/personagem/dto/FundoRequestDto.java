package br.edu.ifba.prg04.backend.personagem.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record FundoRequestDto(
        @NotBlank(message = "Envie uma imagem!")
        @Size(max = 2000000, message = "A imagem é grande demais!") String fundo) {
}
