
package br.com.resolveaqui.api.service;

import br.com.resolveaqui.api.dto.SolicitacaoExclusaoResponseDTO;
import br.com.resolveaqui.api.model.SolicitacaoExclusao;
import br.com.resolveaqui.api.model.Usuario;
import br.com.resolveaqui.api.repository.SolicitacaoExclusaoRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;

class SolicitacaoExclusaoServiceTest {

    private SolicitacaoExclusaoRepository repository;
    private SolicitacaoExclusaoService service;
    private NotificacaoEmailService notificacaoEmailService;

    @BeforeEach
void configurar() {
    repository = mock(SolicitacaoExclusaoRepository.class);
    notificacaoEmailService = mock(NotificacaoEmailService.class);

    service = new SolicitacaoExclusaoService(
            repository,
            notificacaoEmailService
    );
}

    @Test
    void deveImpedirSolicitacaoSemUsuarioAutenticado() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.solicitar(null, "Motivo de teste.")
        );

        verify(repository, never()).save(any());
    }

    @Test
    void deveImpedirSolicitacaoComUsuarioSemId() {

        Usuario usuario = new Usuario(
                "Maria Silva",
                "maria@email.com",
                "123.456.789-00",
                "86999999999",
                "senha-criptografada"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.solicitar(usuario, "Motivo de teste.")
        );
    }

    @Test
    void deveImpedirSolicitacaoDuplicadaPendente() {

        Usuario usuario = mock(Usuario.class);
        when(usuario.getId()).thenReturn(1L);
        when(usuario.getEmail()).thenReturn("maria@email.com");
when(usuario.getNome()).thenReturn("Maria Silva");

        when(repository.existsByUsuarioIdAndStatus(1L, "PENDENTE"))
                .thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.solicitar(usuario, "Motivo de teste.")
        );

        verify(repository, never()).save(any());
    }

    @Test
    void deveImpedirMotivoComMaisDeMilCaracteres() {

        Usuario usuario = mock(Usuario.class);
        when(usuario.getId()).thenReturn(1L);

        when(repository.existsByUsuarioIdAndStatus(1L, "PENDENTE"))
                .thenReturn(false);

        String motivo = "A".repeat(1001);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.solicitar(usuario, motivo)
        );

        verify(repository, never()).save(any());
    }

    @Test
    void deveListarTodasAsSolicitacoes() {

        when(repository.findAllByOrderByDataSolicitacaoDesc())
                .thenReturn(List.of());

        List<SolicitacaoExclusaoResponseDTO> resultado =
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
                () -> service.analisar(99L, "APROVADA")
        );
    }

    @Test
    void naoDeveAnalisarSolicitacaoJaAnalisada() {

        SolicitacaoExclusao solicitacao =
                mock(SolicitacaoExclusao.class);

        when(repository.findById(1L))
                .thenReturn(Optional.of(solicitacao));

        when(solicitacao.getStatus())
                .thenReturn("APROVADA");

        assertThrows(
                IllegalArgumentException.class,
                () -> service.analisar(1L, "RECUSADA")
        );

        verify(repository, never()).save(any());
    }

    @Test
    void naoDeveAceitarDecisaoInvalida() {

        SolicitacaoExclusao solicitacao =
                mock(SolicitacaoExclusao.class);

        when(repository.findById(1L))
                .thenReturn(Optional.of(solicitacao));

        when(solicitacao.getStatus())
                .thenReturn("PENDENTE");

        assertThrows(
                IllegalArgumentException.class,
                () -> service.analisar(1L, "CANCELADA")
        );

        verify(repository, never()).save(any());
    }


@Test
void deveRegistrarSolicitacaoComSucesso() {

    Usuario usuario = mock(Usuario.class);
when(usuario.getId()).thenReturn(1L);
when(usuario.getEmail()).thenReturn("maria@email.com");
when(usuario.getNome()).thenReturn("Maria Silva");

    when(repository.existsByUsuarioIdAndStatus(1L, "PENDENTE"))
            .thenReturn(false);

    when(repository.save(any(SolicitacaoExclusao.class)))
            .thenAnswer(invocacao -> invocacao.getArgument(0));

    SolicitacaoExclusao resultado =
            service.solicitar(usuario, "Desejo excluir minha conta.");

    assertNotNull(resultado);
    verify(repository).save(any(SolicitacaoExclusao.class));
    verify(notificacaoEmailService).enviarEmail(
        eq("maria@email.com"),
        eq("Solicitação de exclusão recebida - Resolve Aqui"),
        contains("Status: Pendente")
);
}

@Test
void deveAprovarSolicitacaoPendente() {

    SolicitacaoExclusao solicitacao =
            mock(SolicitacaoExclusao.class);

    when(repository.findById(1L))
            .thenReturn(Optional.of(solicitacao));

    when(solicitacao.getStatus()).thenReturn("PENDENTE");
    Usuario usuario = mock(Usuario.class);
when(usuario.getEmail()).thenReturn("maria@email.com");
when(usuario.getNome()).thenReturn("Maria Silva");
when(solicitacao.getUsuario()).thenReturn(usuario);

    when(repository.save(solicitacao)).thenReturn(solicitacao);

    SolicitacaoExclusaoResponseDTO resultado =
            service.analisar(1L, "APROVADA");

    assertNotNull(resultado);
    verify(solicitacao).setStatus("APROVADA");
    verify(repository).save(solicitacao);
    verify(notificacaoEmailService).enviarEmail(
        eq("maria@email.com"),
        eq("Resultado da solicitação de exclusão - Resolve Aqui"),
        contains("Status: APROVADA")
);
}

@Test
void deveRecusarSolicitacaoPendente() {

    SolicitacaoExclusao solicitacao =
            mock(SolicitacaoExclusao.class);

    when(repository.findById(2L))
            .thenReturn(Optional.of(solicitacao));

    when(solicitacao.getStatus()).thenReturn("PENDENTE");
    Usuario usuario = mock(Usuario.class);
when(usuario.getEmail()).thenReturn("maria@email.com");
when(usuario.getNome()).thenReturn("Maria Silva");
when(solicitacao.getUsuario()).thenReturn(usuario);

    when(repository.save(solicitacao)).thenReturn(solicitacao);

    SolicitacaoExclusaoResponseDTO resultado =
            service.analisar(2L, "RECUSADA");

    assertNotNull(resultado);
    verify(solicitacao).setStatus("RECUSADA");
    verify(repository).save(solicitacao);
    verify(notificacaoEmailService).enviarEmail(
        eq("maria@email.com"),
        eq("Resultado da solicitação de exclusão - Resolve Aqui"),
        contains("Status: RECUSADA")
);
}

@Test
void deveRegistrarSolicitacaoComMotivoNulo() {

    Usuario usuario = mock(Usuario.class);
    when(usuario.getId()).thenReturn(2L);

    when(repository.existsByUsuarioIdAndStatus(2L, "PENDENTE"))
            .thenReturn(false);

    when(repository.save(any(SolicitacaoExclusao.class)))
            .thenAnswer(invocacao -> invocacao.getArgument(0));

    SolicitacaoExclusao resultado =
            service.solicitar(usuario, null);

    assertNotNull(resultado);

    verify(repository).save(any(SolicitacaoExclusao.class));
}

}