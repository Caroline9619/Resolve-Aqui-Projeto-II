package br.com.resolveaqui.api.dto;

import br.com.resolveaqui.api.model.Atendimento;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record AtendimentoResponseDTO(

        Long id,
        String descricao,
        LocalDateTime dataAtendimento,
        Long ocorrenciaId,
        String tipoDecisao,
        String profissionalResponsavel,
        LocalDate prazoResolucao,
        String registradoPor

) {

    public static AtendimentoResponseDTO fromEntity(
            Atendimento atendimento) {

        return new AtendimentoResponseDTO(
                atendimento.getId(),
                atendimento.getDescricao(),
                atendimento.getDataAtendimento(),
                atendimento.getOcorrencia().getId(),
                atendimento.getTipoDecisao(),
                atendimento.getProfissionalResponsavel(),
                atendimento.getPrazoResolucao(),
                atendimento.getRegistradoPor()
        );
    }
}