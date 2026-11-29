
package br.com.resolveaqui.api.dto;

import java.time.LocalDateTime;

import br.com.resolveaqui.api.model.HistoricoOcorrencia;

public record HistoricoOcorrenciaResponseDTO(
        Long id,
        String protocolo,
        LocalDateTime dataMovimentacao,
        String perfil,
        String acaoRealizada,
        String statusFinal
) {

    public static HistoricoOcorrenciaResponseDTO fromEntity(
            HistoricoOcorrencia historico) {

        return new HistoricoOcorrenciaResponseDTO(
                historico.getId(),
                historico.getOcorrencia().getProtocolo(),
                historico.getDataMovimentacao(),
                historico.getPerfil(),
                historico.getAcaoRealizada(),
                historico.getStatusFinal()
        );
    }
}
