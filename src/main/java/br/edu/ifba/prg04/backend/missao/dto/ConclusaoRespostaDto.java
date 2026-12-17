package br.edu.ifba.prg04.backend.missao.dto;

/** O que volta ao concluir uma missão ou um passo: quanto ganhou e a mensagem de motivação. */
public record ConclusaoRespostaDto(int xpGanho, int nivel, boolean subiuDeNivel, String mensagem) {
}
