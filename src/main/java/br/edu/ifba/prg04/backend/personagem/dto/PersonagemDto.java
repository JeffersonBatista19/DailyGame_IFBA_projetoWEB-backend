package br.edu.ifba.prg04.backend.personagem.dto;

import br.edu.ifba.prg04.backend.personagem.entity.Personagem;

public record PersonagemDto(String nome, String foto, int xp, int nivel, int moedas, String fundoPersonalizado) {

    public static PersonagemDto de(Personagem p) {
        return new PersonagemDto(p.getNome(), p.getFoto(), p.getXp(), p.getNivel(), p.getMoedas(), p.getFundo());
    }
}
