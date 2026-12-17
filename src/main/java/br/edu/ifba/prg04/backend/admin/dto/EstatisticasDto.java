package br.edu.ifba.prg04.backend.admin.dto;

/** Números gerais do sistema, sem dados pessoais. */
public record EstatisticasDto(long usuarios, long usuariosAtivos, long missoesConcluidas, long chefesDerrotados,
                              long diasEmDescanso, long recompensasResgatadas) {
}
