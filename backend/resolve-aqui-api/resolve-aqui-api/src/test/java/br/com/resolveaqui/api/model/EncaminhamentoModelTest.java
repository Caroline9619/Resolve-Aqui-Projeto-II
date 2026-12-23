package br.com.resolveaqui.api.model;

import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class EncaminhamentoModelTest {

    @Test
    void deveCriarEncaminhamentoPeloConstrutor() {
        String observacao = "Encaminhado para atendimento";
        LocalDateTime data = LocalDateTime.of(2026, 12, 20, 10, 30);
        Ocorrencia ocorrencia = new Ocorrencia();
        Orgao orgao = new Orgao();

        Encaminhamento encaminhamento = new Encaminhamento(
                observacao, data, ocorrencia, orgao
        );

        assertEquals(observacao, encaminhamento.getObservacao());
        assertEquals(data, encaminhamento.getDataEncaminhamento());
        assertEquals(ocorrencia, encaminhamento.getOcorrencia());
        assertEquals(orgao, encaminhamento.getOrgao());
        assertNull(encaminhamento.getId());
    }

    @Test
    void deveAlterarObservacao() {
        Encaminhamento encaminhamento = new Encaminhamento();

        encaminhamento.setObservacao("Nova observação");

        assertEquals("Nova observação", encaminhamento.getObservacao());
    }

    @Test
    void deveAlterarDataEncaminhamento() {
        Encaminhamento encaminhamento = new Encaminhamento();
        LocalDateTime data = LocalDateTime.of(2026, 12, 22, 15, 0);

        encaminhamento.setDataEncaminhamento(data);

        assertEquals(data, encaminhamento.getDataEncaminhamento());
    }

    @Test
    void deveAlterarOcorrencia() {
        Encaminhamento encaminhamento = new Encaminhamento();
        Ocorrencia ocorrencia = new Ocorrencia();

        encaminhamento.setOcorrencia(ocorrencia);

        assertEquals(ocorrencia, encaminhamento.getOcorrencia());
    }

    @Test
    void deveAlterarOrgao() {
        Encaminhamento encaminhamento = new Encaminhamento();
        Orgao orgao = new Orgao();

        encaminhamento.setOrgao(orgao);

        assertEquals(orgao, encaminhamento.getOrgao());
    }
}
