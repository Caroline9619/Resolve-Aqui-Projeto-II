
package br.com.resolveaqui.api.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

class SolicitacaoDadosModelTest {

    @Test
    void deveCriarSolicitacaoComConstrutorVazio() {
        SolicitacaoDados solicitacao = new SolicitacaoDados();

        assertNull(solicitacao.getId());
        assertNull(solicitacao.getUsuario());
        assertNull(solicitacao.getTipo());
        assertEquals("PENDENTE", solicitacao.getStatus());
        assertNull(solicitacao.getDataSolicitacao());
    }

    @Test
    void deveCriarSolicitacaoComUsuarioETipo() {
        Usuario usuario = new Usuario();

        SolicitacaoDados solicitacao =
                new SolicitacaoDados(usuario, "ACESSO_DADOS");

        assertEquals(usuario, solicitacao.getUsuario());
        assertEquals("ACESSO_DADOS", solicitacao.getTipo());
        assertEquals("PENDENTE", solicitacao.getStatus());
        assertNotNull(solicitacao.getDataSolicitacao());
    }

    @Test
    void deveRegistrarDataDaSolicitacao() {
        LocalDateTime antes = LocalDateTime.now();

        SolicitacaoDados solicitacao =
                new SolicitacaoDados(new Usuario(), "ACESSO_DADOS");

        LocalDateTime depois = LocalDateTime.now();

        assertNotNull(solicitacao.getDataSolicitacao());
        assertFalse(solicitacao.getDataSolicitacao().isBefore(antes));
        assertFalse(solicitacao.getDataSolicitacao().isAfter(depois));
    }

    @Test
    void deveAlterarStatusParaAprovada() {
        SolicitacaoDados solicitacao = new SolicitacaoDados();

        solicitacao.setStatus("APROVADA");

        assertEquals("APROVADA", solicitacao.getStatus());
    }

    @Test
    void deveAlterarStatusParaRecusada() {
        SolicitacaoDados solicitacao = new SolicitacaoDados();

        solicitacao.setStatus("RECUSADA");

        assertEquals("RECUSADA", solicitacao.getStatus());
    }
}
