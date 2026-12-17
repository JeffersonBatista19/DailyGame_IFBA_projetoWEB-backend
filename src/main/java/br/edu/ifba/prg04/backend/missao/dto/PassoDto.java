package br.edu.ifba.prg04.backend.missao.dto;

import br.edu.ifba.prg04.backend.missao.entity.Passo;

public record PassoDto(Long id, String titulo, boolean feito) {

    public static PassoDto de(Passo p) {
        return new PassoDto(p.getId(), p.getTitulo(), p.isFeito());
    }
}
