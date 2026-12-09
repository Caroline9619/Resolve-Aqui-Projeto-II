
package br.com.resolveaqui.api.dto;

import java.time.LocalDateTime;

import br.com.resolveaqui.api.model.SolicitacaoDados;

public record SolicitacaoDadosResponseDTO(
        Long id,
        String tipo,
        String status,
        LocalDateTime dataSolicitacao) {

    public static SolicitacaoDadosResponseDTO fromEntity(
            SolicitacaoDados solicitacao) {

        return new SolicitacaoDadosResponseDTO(
                solicitacao.getId(),
                solicitacao.getTipo(),
                solicitacao.getStatus(),
                solicitacao.getDataSolicitacao()
        );
    }
}