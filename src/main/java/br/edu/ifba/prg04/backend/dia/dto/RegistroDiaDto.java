package br.edu.ifba.prg04.backend.dia.dto;

import br.edu.ifba.prg04.backend.dia.entity.Modo;

import java.time.LocalDate;
import java.util.List;

/** O dia de hoje: modo escolhido (pode ser vazio), descansos feitos, total de lenhas e sugestão de descanso. */
public record RegistroDiaDto(LocalDate data, Modo modo, List<String> descansos, int lenhas, boolean sugerirDescanso,
                             String mensagem) {
}
