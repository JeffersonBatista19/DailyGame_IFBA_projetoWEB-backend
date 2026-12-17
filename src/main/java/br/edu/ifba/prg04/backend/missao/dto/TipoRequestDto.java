package br.edu.ifba.prg04.backend.missao.dto;

import br.edu.ifba.prg04.backend.missao.entity.Tipo;

/** tipo vazio = volta para o cálculo automático. */
public record TipoRequestDto(Tipo tipo) {
}
