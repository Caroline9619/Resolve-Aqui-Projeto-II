
package br.com.resolveaqui.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record AnaliseOcorrenciaRequestDTO(

        @NotBlank(message = "Resultado da análise é obrigatório")
        String resultado,

        String observacao,

        @NotNull(message = "ID da ocorrência é obrigatório")
        Long ocorrenciaId,

        String solucaoServidor,

        String profissionalResponsavel,

        LocalDate prazoResolucao,

        String decisao,

        String justificativaEncaminhamento

) {
}
