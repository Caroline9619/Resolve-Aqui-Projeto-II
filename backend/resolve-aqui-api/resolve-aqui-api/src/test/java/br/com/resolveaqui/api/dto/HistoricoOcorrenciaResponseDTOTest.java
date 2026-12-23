
package br.com.resolveaqui.api.dto;

import br.com.resolveaqui.api.model.HistoricoOcorrencia;
import br.com.resolveaqui.api.model.Ocorrencia;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class HistoricoOcorrenciaResponseDTOTest {

    @Test
    void deveConverterHistoricoEmResponseDTO() {

        Ocorrencia ocorrencia = new Ocorrencia();
        ocorrencia.setProtocolo("RA-2026-000001");

        HistoricoOcorrencia historico = new HistoricoOcorrencia(
                ocorrencia,
                "SERVIDOR",
                "Ocorrência encaminhada para atendimento.",
                "ENCAMINHADA"
        );

        ReflectionTestUtils.setField(historico, "id", 1L);

        LocalDateTime data = LocalDateTime.of(2026, 12, 23, 10, 30);
        ReflectionTestUtils.setField(historico, "dataMovimentacao", data);

        HistoricoOcorrenciaResponseDTO dto =
                HistoricoOcorrenciaResponseDTO.fromEntity(historico);

        assertNotNull(dto);
        assertEquals(1L, dto.id());
        assertEquals("RA-2026-000001", dto.protocolo());
        assertEquals(data, dto.dataMovimentacao());
        assertEquals("SERVIDOR", dto.perfil());
        assertEquals(
                "Ocorrência encaminhada para atendimento.",
                dto.acaoRealizada()
        );
        assertEquals("ENCAMINHADA", dto.statusFinal());
    }
}
