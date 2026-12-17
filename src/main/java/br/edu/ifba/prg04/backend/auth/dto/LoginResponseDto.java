package br.edu.ifba.prg04.backend.auth.dto;

public record LoginResponseDto(String token, PerfilDto perfil) {
}
