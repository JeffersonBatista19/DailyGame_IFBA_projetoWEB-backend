package br.edu.ifba.prg04.backend.usuario.dto;

import br.edu.ifba.prg04.backend.usuario.entity.Papel;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de ENTRADA (input) da atualização — o que a API recebe no PUT /usuarios/update.
 *
 * Aula 20: diferente do POST, aqui o id É necessário,
 * porque é por ele que sabemos qual usuário vai ser atualizado.
 *
 * @author Jefferson Batista
 */
// Aula 21: validações do PUT. Aqui o id é obrigatório e a senha é opcional
// (se vier, precisa respeitar o tamanho mínimo).
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UsuarioPutRequestDto {

    /** O id do usuário que será atualizado (id). */
    @JsonProperty(value = "id")
    @NotNull(message = "O id é obrigatório para atualizar!")
    private Long id;

    /** O nome do usuário (nome). */
    @JsonProperty(value = "nome")
    @NotBlank(message = "O nome é obrigatório!")
    @Size(min = 3, max = 100, message = "O nome precisa ter entre 3 e 100 caracteres!")
    private String nome;

    /** O email do usuário (email). */
    @JsonProperty(value = "email")
    @NotBlank(message = "O e-mail é obrigatório!")
    @Email(message = "E-mail inválido!")
    private String email;

    /** A nova senha (senha). Opcional: se não vier, a senha atual é mantida. */
    @JsonProperty(value = "senha")
    @Size(min = 6, max = 50, message = "A senha precisa ter entre 6 e 50 caracteres!")
    private String senha;

    /** O status do usuário (status). */
    @JsonProperty(value = "status")
    @Pattern(regexp = "Ativo|Inativo|Pendente", message = "O status deve ser Ativo, Inativo ou Pendente!")
    private String status;

    /** O papel do usuário (papel). Opcional: se não vier, fica USER (no PUT, mantém o atual). */
    @JsonProperty(value = "papel")
    private Papel papel;
}
