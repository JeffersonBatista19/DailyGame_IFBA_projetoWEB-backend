package br.edu.ifba.prg04.backend.mensagem.dto;

import br.edu.ifba.prg04.backend.mensagem.entity.Gatilho;
import br.edu.ifba.prg04.backend.mensagem.entity.Mensagem;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MensagemDto(
        Long id,
        @NotBlank(message = "O texto é obrigatório!")
        @Size(max = 300, message = "O texto pode ter no máximo 300 caracteres!") String texto,
        @NotNull(message = "Escolha quando a mensagem aparece!") Gatilho gatilho,
        boolean ativa) {

    public static MensagemDto de(Mensagem m) {
        return new MensagemDto(m.getId(), m.getTexto(), m.getGatilho(), m.isAtiva());
    }
}
