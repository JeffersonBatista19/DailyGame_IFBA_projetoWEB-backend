package br.edu.ifba.prg04.backend.usuario.dto;

import br.edu.ifba.prg04.backend.usuario.entity.Papel;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de SAÍDA (output) — o que a API devolve quando mostra um usuário.
 *
 * Aula 20: aqui NÃO vai a senha, assim nenhum dado sensível sai da API.
 * Projeto: este DTO agora é usado só no painel do admin, então passou a levar
 * também o id (para editar e excluir) e o papel. A senha continua de fora.
 *
 * @author Jefferson Batista
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UsuarioGetResponseDto {

    /** O id do usuário (id). */
    @JsonProperty(value = "id")
    private Long id;

    /** O nome do usuário (nome). */
    @JsonProperty(value = "nome")
    private String nome;

    /** O email do usuário (email). */
    @JsonProperty(value = "email")
    private String email;

    /** O status do usuário (status): Ativo, Inativo ou Pendente. */
    @JsonProperty(value = "status")
    private String status;

    /** O papel do usuário (papel): USER ou ADMIN. */
    @JsonProperty(value = "papel")
    private Papel papel;
}
