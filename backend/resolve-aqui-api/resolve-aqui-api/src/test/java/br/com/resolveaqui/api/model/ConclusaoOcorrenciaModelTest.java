package br.com.resolveaqui.api.model;

import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class ConclusaoOcorrenciaModelTest {

    @Test
    void deveCriarConclusaoPeloConstrutor() {
        String resultado = "Problema resolvido com sucesso";
        LocalDateTime data = LocalDateTime.of(2026, 12, 20, 14, 30);
        Ocorrencia ocorrencia = new Ocorrencia();

        ConclusaoOcorrencia conclusao = new ConclusaoOcorrencia(
                resultado, data, ocorrencia
        );

        assertEquals(resultado, conclusao.getResultado());
        assertEquals(data, conclusao.getDataConclusao());
        assertEquals(ocorrencia, conclusao.getOcorrencia());
        assertNull(conclusao.getId());
    }

    @Test
    void deveAlterarResultado() {
        ConclusaoOcorrencia conclusao = new ConclusaoOcorrencia();

        conclusao.setResultado("Serviço concluído");

        assertEquals("Serviço concluído", conclusao.getResultado());
    }

    @Test
    void deveAlterarDataConclusao() {
        ConclusaoOcorrencia conclusao = new ConclusaoOcorrencia();
        LocalDateTime data = LocalDateTime.of(2026, 12, 22, 16, 0);

        conclusao.setDataConclusao(data);

        assertEquals(data, conclusao.getDataConclusao());
    }

    @Test
    void deveAlterarOcorrencia() {
        ConclusaoOcorrencia conclusao = new ConclusaoOcorrencia();
        Ocorrencia ocorrencia = new Ocorrencia();

        conclusao.setOcorrencia(ocorrencia);

        assertEquals(ocorrencia, conclusao.getOcorrencia());
    }
}
