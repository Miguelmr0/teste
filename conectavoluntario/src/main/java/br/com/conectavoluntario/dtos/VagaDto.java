
package br.com.conectavoluntario.dtos;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record VagaDto(

    @NotNull(message = "O ID da instituição é obrigatório")
    Long idInstituicao,

    @NotNull(message = "O ID da categoria é obrigatório")
    Long idCategoria,

    @NotBlank(message = "O título da vaga é obrigatório")
    String tituloVaga,

    @NotBlank(message = "O local é obrigatório")
    String local,

    @NotBlank(message = "A descrição é obrigatória")
    String descricao,

    @NotBlank(message = "As habilidades requeridas são obrigatórias")
    String habilidadesRequeridas,

    @Positive(message = "O limite de vagas deve ser maior que zero")
    int vagasLimite,

    @NotNull(message = "A data do evento é obrigatória")
    LocalDate dataEvento

) {
}
