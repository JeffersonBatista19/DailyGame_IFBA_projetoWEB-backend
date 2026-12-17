package br.edu.ifba.prg04.backend.cenario.dto;

import br.edu.ifba.prg04.backend.cenario.entity.Cenario;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CenarioDto(
        Long id,
        @NotBlank(message = "O nome é obrigatório!")
        @Size(max = 60, message = "O nome pode ter no máximo 60 caracteres!") String nome,
        @NotBlank(message = "O arquivo é obrigatório!")
        @Size(max = 2000000, message = "A imagem é grande demais!") String arquivo,
        @Size(max = 150, message = "O crédito pode ter no máximo 150 caracteres!") String credito,
        boolean ativa) {

    public static CenarioDto de(Cenario c) {
        return new CenarioDto(c.getId(), c.getNome(), c.getArquivo(), c.getCredito(), c.isAtiva());
    }
}
