
package br.com.resolveaqui.api.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

class AtendimentoModelTest {

    @Test
    void deveCriarAtendimentoPeloConstrutor() {
        String descricao = "Equipe enviada para verificar a ocorrência";
        LocalDateTime data = LocalDateTime.of(2026, 12, 20, 10, 30);
        Ocorrencia ocorrencia = new Ocorrencia();

        Atendimento atendimento = new Atendimento(
                descricao, data, ocorrencia
        );

        assertEquals(descricao, atendimento.getDescricao());
        assertEquals(data, atendimento.getDataAtendimento());
        assertEquals(ocorrencia, atendimento.getOcorrencia());
        assertNull(atendimento.getId());
        assertNull(atendimento.getTipoDecisao());
        assertNull(atendimento.getProfissionalResponsavel());
        assertNull(atendimento.getPrazoResolucao());
        assertNull(atendimento.getRegistradoPor());
    }

    @Test
    void deveCriarAtendimentoPeloConstrutorVazio() {
        Atendimento atendimento = new Atendimento();

        assertNull(atendimento.getId());
        assertNull(atendimento.getDescricao());
        assertNull(atendimento.getDataAtendimento());
        assertNull(atendimento.getOcorrencia());
        assertNull(atendimento.getTipoDecisao());
        assertNull(atendimento.getProfissionalResponsavel());
        assertNull(atendimento.getPrazoResolucao());
        assertNull(atendimento.getRegistradoPor());
    }

    @Test
    void deveAlterarDescricao() {
        Atendimento atendimento = new Atendimento();

        atendimento.setDescricao("Nova descrição");

        assertEquals("Nova descrição", atendimento.getDescricao());
    }

    @Test
    void deveAlterarDataAtendimento() {
        Atendimento atendimento = new Atendimento();
        LocalDateTime data = LocalDateTime.of(2026, 12, 22, 14, 0);

        atendimento.setDataAtendimento(data);

        assertEquals(data, atendimento.getDataAtendimento());
    }

    @Test
    void deveAlterarOcorrencia() {
        Atendimento atendimento = new Atendimento();
        Ocorrencia ocorrencia = new Ocorrencia();

        atendimento.setOcorrencia(ocorrencia);

        assertEquals(ocorrencia, atendimento.getOcorrencia());
    }

    @Test
    void deveAlterarTipoDecisao() {
        Atendimento atendimento = new Atendimento();

        atendimento.setTipoDecisao("MANUTENCAO");

        assertEquals("MANUTENCAO", atendimento.getTipoDecisao());
    }

    @Test
    void deveAlterarProfissionalResponsavel() {
        Atendimento atendimento = new Atendimento();

        atendimento.setProfissionalResponsavel("João Silva");

        assertEquals("João Silva", atendimento.getProfissionalResponsavel());
    }

    @Test
    void deveAlterarPrazoResolucao() {
        Atendimento atendimento = new Atendimento();
        LocalDate prazo = LocalDate.of(2026, 12, 30);

        atendimento.setPrazoResolucao(prazo);

        assertEquals(prazo, atendimento.getPrazoResolucao());
    }

    @Test
    void deveAlterarRegistradoPor() {
        Atendimento atendimento = new Atendimento();

        atendimento.setRegistradoPor("GESTOR");

        assertEquals("GESTOR", atendimento.getRegistradoPor());
    }
}
