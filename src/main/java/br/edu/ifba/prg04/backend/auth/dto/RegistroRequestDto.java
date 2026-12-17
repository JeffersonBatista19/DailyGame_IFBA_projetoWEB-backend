package br.edu.ifba.prg04.backend.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Projeto: cadastro pelo site. Mesmas validações do UsuarioPostRequestDto.
public record RegistroRequestDto(
        @NotBlank(message = "O nome é obrigatório!")
        @Size(min = 3, max = 100, message = "O nome precisa ter entre 3 e 100 caracteres!") String nome,
        @NotBlank(message = "O e-mail é obrigatório!")
        @Email(message = "E-mail inválido!") String email,
        @NotBlank(message = "A senha é obrigatória!")
        @Size(min = 6, max = 50, message = "A senha precisa ter entre 6 e 50 caracteres!") String senha) {
}
