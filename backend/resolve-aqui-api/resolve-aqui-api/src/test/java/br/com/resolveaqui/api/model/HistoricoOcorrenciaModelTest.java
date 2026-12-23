
package br.com.resolveaqui.api.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

class HistoricoOcorrenciaModelTest {

    @Test
    void deveCriarHistoricoPeloConstrutor() {
        Ocorrencia ocorrencia = new Ocorrencia();

        HistoricoOcorrencia historico = new HistoricoOcorrencia(
                ocorrencia,
                "GESTOR",
                "Ocorrência analisada",
                "EM_ANALISE"
        );

        assertEquals(ocorrencia, historico.getOcorrencia());
        assertEquals("GESTOR", historico.getPerfil());
        assertEquals("Ocorrência analisada", historico.getAcaoRealizada());
        assertEquals("EM_ANALISE", historico.getStatusFinal());
        assertNull(historico.getDataMovimentacao());
        assertNull(historico.getId());
    }

    @Test
    void deveDefinirDataMovimentacaoAntesDeSalvar() {
        HistoricoOcorrencia historico = new HistoricoOcorrencia();

        LocalDateTime antes = LocalDateTime.now();

        historico.antesDeSalvar();

        LocalDateTime depois = LocalDateTime.now();

        assertNotNull(historico.getDataMovimentacao());
        assertFalse(historico.getDataMovimentacao().isBefore(antes));
        assertFalse(historico.getDataMovimentacao().isAfter(depois));
    }

    @Test
    void naoDeveAlterarDataMovimentacaoJaInformada() {
        HistoricoOcorrencia historico = new HistoricoOcorrencia();

        LocalDateTime dataInformada = LocalDateTime.of(2026, 5, 10, 14, 30);

        // A data é preenchida pelo JPA na persistência.
        // Neste teste, usamos reflexão para simular esse estado.
        try {
            var campo = HistoricoOcorrencia.class
                    .getDeclaredField("dataMovimentacao");

            campo.setAccessible(true);
            campo.set(historico, dataInformada);

        } catch (ReflectiveOperationException e) {
            fail("Não foi possível configurar a data do histórico.");
        }

        historico.antesDeSalvar();

        assertEquals(dataInformada, historico.getDataMovimentacao());
    }

    @Test
    void deveAlterarOcorrenciaPeloSetter() {
        HistoricoOcorrencia historico = new HistoricoOcorrencia();
        Ocorrencia ocorrencia = new Ocorrencia();

        historico.setOcorrencia(ocorrencia);

        assertEquals(ocorrencia, historico.getOcorrencia());
    }
}
