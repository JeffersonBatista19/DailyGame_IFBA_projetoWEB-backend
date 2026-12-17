package br.edu.ifba.prg04.backend.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequestDto(
        @NotBlank(message = "O e-mail é obrigatório!") String email,
        @NotBlank(message = "A senha é obrigatória!") String senha) {
}
