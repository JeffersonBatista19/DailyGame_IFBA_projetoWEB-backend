package br.edu.ifba.prg04.backend.conquista.dto;

import br.edu.ifba.prg04.backend.conquista.entity.Conquista;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Usada pelo admin (criar, editar e listar). */
public record ConquistaDto(
        Long id,
        @NotBlank(message = "O título é obrigatório!")
        @Size(max = 60, message = "O título pode ter no máximo 60 caracteres!") String titulo,
        @NotBlank(message = "A descrição é obrigatória!")
        @Size(max = 150, message = "A descrição pode ter no máximo 150 caracteres!") String descricao,
        @NotBlank(message = "A regra é obrigatória!")
        @Pattern(regexp = "(MISSOES|NIVEL|DESCANSOS|RESGATES|CHEFES):[1-9][0-9]{0,3}",
                message = "Use o formato METRICA:valor (ex.: MISSOES:5). Métricas: MISSOES, NIVEL, DESCANSOS, RESGATES, CHEFES.") String regra) {

    public static ConquistaDto de(Conquista c) {
        return new ConquistaDto(c.getId(), c.getTitulo(), c.getDescricao(), c.getRegra());
    }
}
