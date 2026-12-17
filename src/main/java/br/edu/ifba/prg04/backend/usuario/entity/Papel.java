package br.edu.ifba.prg04.backend.usuario.entity;

/**
 * Papel do usuário no sistema.
 * USER  → usuário comum (usa o jogo)
 * ADMIN → administrador (gerencia usuários e o conteúdo do jogo)
 */
// Projeto: criei o papel para separar quem joga de quem administra.
public enum Papel {
    USER,
    ADMIN
}
