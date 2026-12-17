package br.edu.ifba.prg04.backend.usuario.dto;

import br.edu.ifba.prg04.backend.usuario.entity.Papel;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de ENTRADA (input) do cadastro — o que a API recebe no POST /usuarios/save.
 *
 * Aula 20: não recebe o id, porque quem gera o id é o banco de dados.
 *
 * @author Jefferson Batista
 */
// Aula 21: coloquei as validações (constraints) do Bean Validation em cada campo.
// Elas são checadas no controller pelo @Valid, antes de chegar no service.
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UsuarioPostRequestDto {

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

    /** A senha do usuário (senha). */
    @JsonProperty(value = "senha")
    @NotBlank(message = "A senha é obrigatória!")
    @Size(min = 6, max = 50, message = "A senha precisa ter entre 6 e 50 caracteres!")
    private String senha;

    /** O status do usuário (status). Opcional: se não vier, fica "Ativo". */
    @JsonProperty(value = "status")
    @Pattern(regexp = "Ativo|Inativo|Pendente", message = "O status deve ser Ativo, Inativo ou Pendente!")
    private String status;

    /** O papel do usuário (papel). Opcional: se não vier, fica USER. */
    @JsonProperty(value = "papel")
    private Papel papel;
}
