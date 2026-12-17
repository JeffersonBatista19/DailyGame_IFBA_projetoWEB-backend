package br.edu.ifba.prg04.backend.conquista.dto;

import java.time.LocalDate;

/** Conquista como o usuário vê: se já desbloqueou e quando. */
public record ConquistaUsuarioDto(Long id, String titulo, String descricao, boolean conquistada, LocalDate data) {
}
