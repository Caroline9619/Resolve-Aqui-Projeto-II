
package br.com.resolveaqui.api.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import br.com.resolveaqui.api.enums.Prioridade;
import br.com.resolveaqui.api.enums.StatusOcorrencia;

class OcorrenciaModelTest {

    @Test
    void deveCriarOcorrenciaPeloConstrutor() {
        Usuario usuario = new Usuario();
        Orgao orgao = new Orgao();

        Ocorrencia ocorrencia = new Ocorrencia(
                "Buraco na rua",
                "Existe um buraco na via pública",
                "Infraestrutura",
                "Centro",
                "foto.jpg",
                Prioridade.ALTA,
                StatusOcorrencia.REGISTRADA,
                usuario,
                orgao
        );

        assertEquals("Buraco na rua", ocorrencia.getTitulo());
        assertEquals("Existe um buraco na via pública", ocorrencia.getDescricao());
        assertEquals("Infraestrutura", ocorrencia.getCategoria());
        assertEquals("Centro", ocorrencia.getLocalizacao());
        assertEquals("foto.jpg", ocorrencia.getFotoVideo());
        assertEquals(Prioridade.ALTA, ocorrencia.getPrioridade());
        assertEquals(StatusOcorrencia.REGISTRADA, ocorrencia.getStatus());
        assertEquals(usuario, ocorrencia.getUsuario());
        assertEquals(orgao, ocorrencia.getOrgao());
        assertNull(ocorrencia.getId());
        assertNull(ocorrencia.getProtocolo());
        assertNull(ocorrencia.getDataRegistro());
    }

    @Test
    void deveDefinirDataRegistroAntesDeSalvar() {
        Ocorrencia ocorrencia = new Ocorrencia();

        LocalDateTime antes = LocalDateTime.now();

        ocorrencia.antesDeSalvar();

        LocalDateTime depois = LocalDateTime.now();

        assertNotNull(ocorrencia.getDataRegistro());
        assertFalse(ocorrencia.getDataRegistro().isBefore(antes));
        assertFalse(ocorrencia.getDataRegistro().isAfter(depois));
    }

    @Test
    void naoDeveAlterarDataRegistroJaInformada() {
        Ocorrencia ocorrencia = new Ocorrencia();

        LocalDateTime data = LocalDateTime.of(2026, 12, 20, 10, 30);

        ocorrencia.setDataRegistro(data);
        ocorrencia.antesDeSalvar();

        assertEquals(data, ocorrencia.getDataRegistro());
    }

    @Test
    void deveAlterarId() {
        Ocorrencia ocorrencia = new Ocorrencia();

        ocorrencia.setId(10L);

        assertEquals(10L, ocorrencia.getId());
    }

    @Test
    void deveAlterarDadosBasicos() {
        Ocorrencia ocorrencia = new Ocorrencia();

        ocorrencia.setTitulo("Nova ocorrência");
        ocorrencia.setDescricao("Nova descrição");
        ocorrencia.setCategoria("Iluminação");
        ocorrencia.setLocalizacao("Bairro Centro");
        ocorrencia.setFotoVideo("nova-foto.jpg");
        ocorrencia.setProtocolo("RA-2026-000001");

        assertEquals("Nova ocorrência", ocorrencia.getTitulo());
        assertEquals("Nova descrição", ocorrencia.getDescricao());
        assertEquals("Iluminação", ocorrencia.getCategoria());
        assertEquals("Bairro Centro", ocorrencia.getLocalizacao());
        assertEquals("nova-foto.jpg", ocorrencia.getFotoVideo());
        assertEquals("RA-2026-000001", ocorrencia.getProtocolo());
    }

    @Test
    void deveAlterarPrioridadeStatusUsuarioEOrgao() {
        Ocorrencia ocorrencia = new Ocorrencia();

        Usuario usuario = new Usuario();
        Orgao orgao = new Orgao();

        ocorrencia.setPrioridade(Prioridade.CRITICA);
        ocorrencia.setStatus(StatusOcorrencia.EM_ANALISE);
        ocorrencia.setUsuario(usuario);
        ocorrencia.setOrgao(orgao);

        assertEquals(Prioridade.CRITICA, ocorrencia.getPrioridade());
        assertEquals(StatusOcorrencia.EM_ANALISE, ocorrencia.getStatus());
        assertEquals(usuario, ocorrencia.getUsuario());
        assertEquals(orgao, ocorrencia.getOrgao());
    }
}
