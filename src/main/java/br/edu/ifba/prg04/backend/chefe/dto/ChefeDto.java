package br.edu.ifba.prg04.backend.chefe.dto;

import java.time.LocalDate;

/** itens = missões concluídas na semana · dano = % da vida do chefe tirada · resultado = % final (depois de enfrentar). */
public record ChefeDto(Long id, String nome, LocalDate semana, int meta, int itens, int dano, Integer resultado,
                       String mensagem, int xpGanho) {
}
