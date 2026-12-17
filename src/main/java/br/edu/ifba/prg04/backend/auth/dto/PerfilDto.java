package br.edu.ifba.prg04.backend.auth.dto;

import br.edu.ifba.prg04.backend.personagem.dto.PersonagemDto;
import br.edu.ifba.prg04.backend.usuario.entity.Papel;

/** Dados de quem está logado. Nunca inclui a senha. */
public record PerfilDto(Long id, String nome, String email, Papel papel, Long cenarioId, PersonagemDto personagem) {
}
