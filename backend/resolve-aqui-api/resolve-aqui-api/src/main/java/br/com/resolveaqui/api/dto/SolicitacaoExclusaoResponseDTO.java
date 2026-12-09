
package br.com.resolveaqui.api.dto;

import br.com.resolveaqui.api.model.SolicitacaoExclusao;
import java.time.LocalDateTime;

public record SolicitacaoExclusaoResponseDTO(
        Long id,
        String motivo,
        String status,
        LocalDateTime dataSolicitacao) {

    public static SolicitacaoExclusaoResponseDTO fromEntity(
            SolicitacaoExclusao solicitacao) {

        return new SolicitacaoExclusaoResponseDTO(
                solicitacao.getId(),
                solicitacao.getMotivo(),
                solicitacao.getStatus(),
                solicitacao.getDataSolicitacao());
    }
}
