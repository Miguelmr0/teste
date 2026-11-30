
package br.com.conectavoluntario.dtos;

import jakarta.validation.constraints.NotNull;

public record CandidaturaDto(

    @NotNull(message = "O ID da vaga é obrigatório")
    Long idVaga,

    @NotNull(message = "O ID do voluntário é obrigatório")
    Long idVoluntario

) {
}
