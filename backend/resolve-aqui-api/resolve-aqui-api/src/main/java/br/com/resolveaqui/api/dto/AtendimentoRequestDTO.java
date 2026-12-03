package br.com.resolveaqui.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record AtendimentoRequestDTO(

        @NotBlank(message = "Descrição do atendimento é obrigatória")
        String descricao,

        @NotNull(message = "ID da ocorrência é obrigatório")
        Long ocorrenciaId,

        String tipoDecisao,

        String profissionalResponsavel,

        LocalDate prazoResolucao,

        String registradoPor

) {
}