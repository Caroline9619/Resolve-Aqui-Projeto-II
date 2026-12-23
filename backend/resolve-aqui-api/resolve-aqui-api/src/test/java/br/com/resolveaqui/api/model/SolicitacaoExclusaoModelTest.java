
package br.com.resolveaqui.api.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

class SolicitacaoExclusaoModelTest {

    @Test
    void deveCriarSolicitacaoComConstrutorVazio() {
        SolicitacaoExclusao solicitacao = new SolicitacaoExclusao();

        assertNull(solicitacao.getId());
        assertNull(solicitacao.getUsuario());
        assertNull(solicitacao.getMotivo());
        assertEquals("PENDENTE", solicitacao.getStatus());
        assertNull(solicitacao.getDataSolicitacao());
    }

    @Test
    void deveCriarSolicitacaoComUsuarioEMotivo() {
        Usuario usuario = new Usuario();

        SolicitacaoExclusao solicitacao =
                new SolicitacaoExclusao(usuario, "Não desejo mais utilizar o sistema.");

        assertEquals(usuario, solicitacao.getUsuario());
        assertEquals("Não desejo mais utilizar o sistema.", solicitacao.getMotivo());
        assertEquals("PENDENTE", solicitacao.getStatus());
        assertNotNull(solicitacao.getDataSolicitacao());
    }

    @Test
    void deveRegistrarDataDaSolicitacao() {
        LocalDateTime antes = LocalDateTime.now();

        SolicitacaoExclusao solicitacao =
                new SolicitacaoExclusao(new Usuario(), "Motivo de teste");

        LocalDateTime depois = LocalDateTime.now();

        assertNotNull(solicitacao.getDataSolicitacao());
        assertFalse(solicitacao.getDataSolicitacao().isBefore(antes));
        assertFalse(solicitacao.getDataSolicitacao().isAfter(depois));
    }

    @Test
    void deveAlterarStatusParaAprovada() {
        SolicitacaoExclusao solicitacao = new SolicitacaoExclusao();

        solicitacao.setStatus("APROVADA");

        assertEquals("APROVADA", solicitacao.getStatus());
    }

    @Test
    void deveAlterarStatusParaRecusada() {
        SolicitacaoExclusao solicitacao = new SolicitacaoExclusao();

        solicitacao.setStatus("RECUSADA");

        assertEquals("RECUSADA", solicitacao.getStatus());
    }
}
