
package br.com.conectavoluntario.dtos;

import java.time.LocalDate;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;

public record VoluntarioDto(

    @NotBlank(message = "O nome é obrigatório")
    String nome,

    @NotBlank(message = "O CPF é obrigatório")
    String cpf,

    @NotNull(message = "A data de nascimento é obrigatória")
    @Past(message = "A data de nascimento deve estar no passado")
    LocalDate dataNascimento,

    @NotBlank(message = "O e-mail é obrigatório")
    @Email(message = "Informe um e-mail válido")
    String email,

    @NotBlank(message = "A senha é obrigatória")
    @Pattern(
        regexp = "^(?=.*\\d).{8,}$",
        message = "A senha deve ter pelo menos 8 caracteres e um número"
    )
    String senha,

    @NotBlank(message = "O telefone é obrigatório")
    String telefone,

    @NotBlank(message = "A cidade é obrigatória")
    String cidade,

    @NotBlank(message = "As habilidades são obrigatórias")
    String habilidades,

    @NotBlank(message = "A disponibilidade é obrigatória")
    String disponibilidade

) {
}
