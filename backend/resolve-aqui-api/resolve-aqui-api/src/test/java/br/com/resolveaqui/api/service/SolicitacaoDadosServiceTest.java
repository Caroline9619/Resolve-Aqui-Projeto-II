
package br.com.resolveaqui.api.service;

import br.com.resolveaqui.api.dto.SolicitacaoDadosResponseDTO;
import br.com.resolveaqui.api.model.SolicitacaoDados;
import br.com.resolveaqui.api.model.Usuario;
import br.com.resolveaqui.api.repository.SolicitacaoDadosRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;

class SolicitacaoDadosServiceTest {

    private SolicitacaoDadosRepository repository;
private NotificacaoEmailService notificacaoEmailService;
private SolicitacaoDadosService service;

    @BeforeEach
void configurar() {
    repository = mock(SolicitacaoDadosRepository.class);
    notificacaoEmailService = mock(NotificacaoEmailService.class);

    service = new SolicitacaoDadosService(
            repository,
            notificacaoEmailService
    );
}

    @Test
    void naoDeveSolicitarAcessoSemUsuarioAutenticado() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.solicitarAcesso(null)
        );

        verify(repository, never()).save(any());
    }

    
@Test
void naoDeveSolicitarAcessoComUsuarioSemId() {

    Usuario usuario = new Usuario(
            "Maria Silva",
            "maria@email.com",
            "123.456.789-00",
            "86999999999",
            "senha-criptografada"
    );

    assertThrows(
            IllegalArgumentException.class,
            () -> service.solicitarAcesso(usuario)
    );

    verify(repository, never()).save(any());
}

    @Test
    void naoDeveListarSolicitacoesDoUsuarioSemAutenticacao() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.listarMinhasSolicitacoes(null)
        );
    }

    @Test
    void deveListarSolicitacoesDoUsuarioAutenticado() {

        Usuario usuario = mock(Usuario.class);
        when(usuario.getId()).thenReturn(1L);

        when(repository.findByUsuarioId(1L))
                .thenReturn(List.of());

        List<SolicitacaoDadosResponseDTO> resultado =
                service.listarMinhasSolicitacoes(usuario);

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());

        verify(repository).findByUsuarioId(1L);
    }

    @Test
    void deveListarTodasAsSolicitacoes() {

        when(repository.findAllByOrderByDataSolicitacaoDesc())
                .thenReturn(List.of());

        List<SolicitacaoDadosResponseDTO> resultado =
                service.listarTodas();

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());

        verify(repository).findAllByOrderByDataSolicitacaoDesc();
    }

    @Test
    void naoDeveAnalisarSolicitacaoInexistente() {

        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> service.analisarSolicitacao(99L, "APROVADA")
        );
    }

    @Test
    void naoDeveAnalisarSolicitacaoJaAnalisada() {

        SolicitacaoDados solicitacao =
                mock(SolicitacaoDados.class);

        when(repository.findById(1L))
                .thenReturn(Optional.of(solicitacao));

        when(solicitacao.getStatus())
                .thenReturn("APROVADA");

        assertThrows(
                IllegalArgumentException.class,
                () -> service.analisarSolicitacao(1L, "RECUSADA")
        );

        verify(repository, never()).save(any());
    }

    @Test
    void naoDeveAceitarDecisaoInvalida() {

        SolicitacaoDados solicitacao =
                mock(SolicitacaoDados.class);

        when(repository.findById(1L))
                .thenReturn(Optional.of(solicitacao));

        when(solicitacao.getStatus())
                .thenReturn("PENDENTE");

        assertThrows(
                IllegalArgumentException.class,
                () -> service.analisarSolicitacao(1L, "CANCELADA")
        );

        verify(repository, never()).save(any());
    }


@Test
void deveSolicitarAcessoAosDadosComSucesso() {

    Usuario usuario = mock(Usuario.class);
    when(usuario.getId()).thenReturn(1L);
    when(usuario.getEmail()).thenReturn("maria@email.com");
when(usuario.getNome()).thenReturn("Maria Silva");

    when(repository.save(any(SolicitacaoDados.class)))
            .thenAnswer(invocacao -> invocacao.getArgument(0));

    SolicitacaoDadosResponseDTO resultado =
            service.solicitarAcesso(usuario);

    assertNotNull(resultado);
    verify(repository).save(any(SolicitacaoDados.class));
    verify(notificacaoEmailService).enviarEmail(
        eq("maria@email.com"),
        eq("Solicitação de acesso aos dados recebida - Resolve Aqui"),
        contains("Status: Pendente")
);
}

@Test
void deveAprovarSolicitacaoDeAcessoAosDados() {

    SolicitacaoDados solicitacao =
            mock(SolicitacaoDados.class);
            Usuario usuario = mock(Usuario.class);

when(usuario.getEmail()).thenReturn("maria@email.com");
when(usuario.getNome()).thenReturn("Maria Silva");

when(solicitacao.getUsuario()).thenReturn(usuario);

    when(repository.findById(1L))
            .thenReturn(Optional.of(solicitacao));

    when(solicitacao.getStatus()).thenReturn("PENDENTE");

    when(repository.save(solicitacao)).thenReturn(solicitacao);

    SolicitacaoDadosResponseDTO resultado =
            service.analisarSolicitacao(1L, "APROVADA");

    assertNotNull(resultado);
    verify(solicitacao).setStatus("APROVADA");
    verify(repository).save(solicitacao);
    verify(notificacaoEmailService).enviarEmail(
        eq("maria@email.com"),
        eq("Resultado da solicitação de acesso aos dados - Resolve Aqui"),
        contains("Status: APROVADA")
);
}

@Test
void deveRecusarSolicitacaoDeAcessoAosDados() {

    SolicitacaoDados solicitacao =
            mock(SolicitacaoDados.class);

            Usuario usuario = mock(Usuario.class);

when(usuario.getEmail()).thenReturn("maria@email.com");
when(usuario.getNome()).thenReturn("Maria Silva");

when(solicitacao.getUsuario()).thenReturn(usuario);

    when(repository.findById(2L))
            .thenReturn(Optional.of(solicitacao));

    when(solicitacao.getStatus()).thenReturn("PENDENTE");

    when(repository.save(solicitacao)).thenReturn(solicitacao);

    SolicitacaoDadosResponseDTO resultado =
            service.analisarSolicitacao(2L, "RECUSADA");

    assertNotNull(resultado);
    verify(solicitacao).setStatus("RECUSADA");
    verify(repository).save(solicitacao);
    verify(notificacaoEmailService).enviarEmail(
        eq("maria@email.com"),
        eq("Resultado da solicitação de acesso aos dados - Resolve Aqui"),
        contains("Status: RECUSADA")
);
}

@Test
void naoDeveListarSolicitacoesComUsuarioSemId() {

    Usuario usuario = new Usuario(
            "Maria Silva",
            "maria@email.com",
            "123.456.789-00",
            "86999999999",
            "senha-criptografada"
    );

    IllegalArgumentException erro = assertThrows(
            IllegalArgumentException.class,
            () -> service.listarMinhasSolicitacoes(usuario)
    );

    assertEquals("Usuário não autenticado.", erro.getMessage());

    verify(repository, never()).findByUsuarioId(any());
}

}
