
package br.com.conectavoluntario.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record InstituicaoDto(

    @NotBlank(message = "A razão social é obrigatória")
    String razaoSocial,

    @NotBlank(message = "O CNPJ é obrigatório")
    String cnpj,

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

    @NotBlank(message = "A causa principal é obrigatória")
    String causaPrincipal,

    @NotBlank(message = "A descrição é obrigatória")
    String descricao

) {
}
