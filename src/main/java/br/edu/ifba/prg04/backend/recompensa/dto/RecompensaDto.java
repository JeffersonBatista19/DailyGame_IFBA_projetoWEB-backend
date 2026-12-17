package br.edu.ifba.prg04.backend.recompensa.dto;

import br.edu.ifba.prg04.backend.recompensa.entity.Recompensa;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RecompensaDto(
        Long id,
        @NotBlank(message = "O título é obrigatório!")
        @Size(max = 60, message = "O título pode ter no máximo 60 caracteres!") String titulo,
        @Min(value = 1, message = "O preço mínimo é 1 moeda!")
        @Max(value = 100000, message = "O preço máximo é 100000 moedas!") int preco) {

    public static RecompensaDto de(Recompensa r) {
        return new RecompensaDto(r.getId(), r.getTitulo(), r.getPreco());
    }
}
