package br.com.resolveaqui.api.service;

import br.com.resolveaqui.api.dto.HistoricoOcorrenciaResponseDTO;
import br.com.resolveaqui.api.model.HistoricoOcorrencia;
import br.com.resolveaqui.api.model.Ocorrencia;
import br.com.resolveaqui.api.model.Usuario;
import br.com.resolveaqui.api.repository.HistoricoOcorrenciaRepository;
import br.com.resolveaqui.api.repository.OcorrenciaRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HistoricoOcorrenciaServiceTest {

    @Mock
    private HistoricoOcorrenciaRepository historicoRepository;

    @Mock
    private OcorrenciaRepository ocorrenciaRepository;

    @InjectMocks
    private HistoricoOcorrenciaService historicoService;

    private Usuario usuario;
    private Ocorrencia ocorrencia;

    @BeforeEach
    void configurar() {

        usuario = new Usuario();
        ReflectionTestUtils.setField(usuario, "id", 1L);

        ocorrencia = new Ocorrencia();
        ReflectionTestUtils.setField(ocorrencia, "id", 10L);

        ocorrencia.setProtocolo("RA-2026-000010");
        ocorrencia.setUsuario(usuario);

        SecurityContextHolder.clearContext();
    }

    @Test
void deveImpedirConsultaQuandoUsuarioNaoEstaAutenticado() {

    SecurityContextHolder.clearContext();

    IllegalArgumentException erro = assertThrows(
            IllegalArgumentException.class,
            () -> historicoService.consultarPorProtocolo(
                    "RA-2026-000010"
            )
    );

    assertEquals(
            "Usuário não autenticado.",
            erro.getMessage()
    );

    verify(ocorrenciaRepository, never())
            .findByProtocolo(anyString());

    verify(historicoRepository, never())
            .findByOcorrenciaIdOrderByDataMovimentacaoAsc(anyLong());
}

@Test
void deveRejeitarConsultaQuandoOcorrenciaNaoExiste() {

    SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(
                    usuario,
                    null,
                    List.of()
            )
    );

    when(ocorrenciaRepository.findByProtocolo("RA-2026-999999"))
            .thenReturn(Optional.empty());

    IllegalArgumentException erro = assertThrows(
            IllegalArgumentException.class,
            () -> historicoService.consultarPorProtocolo(
                    "RA-2026-999999"
            )
    );

    assertEquals(
            "Ocorrência não encontrada.",
            erro.getMessage()
    );

    verify(historicoRepository, never())
            .findByOcorrenciaIdOrderByDataMovimentacaoAsc(anyLong());
}

@Test
void deveImpedirConsultaDeOcorrenciaDeOutroUsuario() {

    SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(
                    usuario,
                    null,
                    List.of()
            )
    );

    Usuario outroUsuario = new Usuario();
    ReflectionTestUtils.setField(outroUsuario, "id", 2L);

    ocorrencia.setUsuario(outroUsuario);

    when(ocorrenciaRepository.findByProtocolo("RA-2026-000010"))
            .thenReturn(Optional.of(ocorrencia));

    IllegalArgumentException erro = assertThrows(
            IllegalArgumentException.class,
            () -> historicoService.consultarPorProtocolo(
                    "RA-2026-000010"
            )
    );

    assertEquals(
            "Você não tem permissão para consultar esta ocorrência.",
            erro.getMessage()
    );

    verify(historicoRepository, never())
            .findByOcorrenciaIdOrderByDataMovimentacaoAsc(anyLong());
}

@Test
void deveConsultarHistoricoDaPropriaOcorrencia() {

    SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(
                    usuario,
                    null,
                    List.of()
            )
    );

    when(ocorrenciaRepository.findByProtocolo("RA-2026-000010"))
            .thenReturn(Optional.of(ocorrencia));

    when(historicoRepository
            .findByOcorrenciaIdOrderByDataMovimentacaoAsc(10L))
            .thenReturn(List.of());

    List<HistoricoOcorrenciaResponseDTO> resultado =
            historicoService.consultarPorProtocolo(
                    "RA-2026-000010"
            );

    assertNotNull(resultado);
    assertTrue(resultado.isEmpty());

    verify(ocorrenciaRepository).findByProtocolo("RA-2026-000010");
    verify(historicoRepository)
            .findByOcorrenciaIdOrderByDataMovimentacaoAsc(10L);
}

@Test
void deveImpedirConsultaQuandoAutenticacaoNaoEstaValidada() {

    SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(
                    "usuario",
                    null
            )
    );

    IllegalArgumentException erro = assertThrows(
            IllegalArgumentException.class,
            () -> historicoService.consultarPorProtocolo(
                    "RA-2026-000010"
            )
    );

    assertEquals(
            "Usuário não autenticado.",
            erro.getMessage()
    );

    verify(ocorrenciaRepository, never())
            .findByProtocolo(anyString());
}

@Test
void deveImpedirConsultaQuandoPrincipalNaoEhUsuario() {

    SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(
                    "usuario",
                    null,
                    List.of(
                            new org.springframework.security.core.authority.SimpleGrantedAuthority(
                                    "ROLE_CIDADAO"
                            )
                    )
            )
    );

    IllegalArgumentException erro = assertThrows(
            IllegalArgumentException.class,
            () -> historicoService.consultarPorProtocolo(
                    "RA-2026-000010"
            )
    );

    assertEquals(
            "Usuário não autenticado.",
            erro.getMessage()
    );

    verify(ocorrenciaRepository, never())
            .findByProtocolo(anyString());
}

}