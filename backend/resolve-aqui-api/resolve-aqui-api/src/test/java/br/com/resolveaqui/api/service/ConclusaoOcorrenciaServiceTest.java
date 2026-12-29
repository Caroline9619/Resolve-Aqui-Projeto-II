
package br.com.resolveaqui.api.service;

import br.com.resolveaqui.api.dto.ConclusaoOcorrenciaRequestDTO;
import br.com.resolveaqui.api.dto.ConclusaoOcorrenciaResponseDTO;
import br.com.resolveaqui.api.enums.StatusOcorrencia;
import br.com.resolveaqui.api.model.ConclusaoOcorrencia;
import br.com.resolveaqui.api.model.HistoricoOcorrencia;
import br.com.resolveaqui.api.model.Ocorrencia;
import br.com.resolveaqui.api.repository.ConclusaoOcorrenciaRepository;
import br.com.resolveaqui.api.repository.HistoricoOcorrenciaRepository;
import br.com.resolveaqui.api.repository.OcorrenciaRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;

@ExtendWith(MockitoExtension.class)
class ConclusaoOcorrenciaServiceTest {

    @Mock
    private ConclusaoOcorrenciaRepository repository;

    @Mock
    private OcorrenciaRepository ocorrenciaRepository;

    @Mock
    private HistoricoOcorrenciaRepository historicoRepository;

    @Mock
private NotificacaoEmailService notificacaoEmailService;

    @InjectMocks
    private ConclusaoOcorrenciaService conclusaoService;

   private void configurarUsuarioDaOcorrencia(Ocorrencia ocorrencia) {
    br.com.resolveaqui.api.model.Usuario usuario =
            new br.com.resolveaqui.api.model.Usuario(
                    "Maria Silva",
                    "maria@email.com",
                    "123.456.789-00",
                    "86999999999",
                    "senha-criptografada"
            );

    ReflectionTestUtils.setField(ocorrencia, "usuario", usuario);
}

    @Test
    void deveCadastrarConclusaoComSucesso() {

        Ocorrencia ocorrencia = new Ocorrencia(
                "Buraco na rua",
                "Problema na pavimentação",
                "Infraestrutura",
                "Centro",
                null,
                null,
                StatusOcorrencia.EM_ATENDIMENTO,
                null,
                null
        );

        ReflectionTestUtils.setField(ocorrencia, "id", 1L);
        configurarUsuarioDaOcorrencia(ocorrencia);

        ConclusaoOcorrenciaRequestDTO dto =
                new ConclusaoOcorrenciaRequestDTO(
                        "Buraco reparado com sucesso.",
                        1L,
                        "Servidor"
                );

        when(ocorrenciaRepository.findById(1L))
                .thenReturn(Optional.of(ocorrencia));

        when(repository.existsByOcorrencia_Id(1L))
                .thenReturn(false);

        when(repository.save(any(ConclusaoOcorrencia.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        ConclusaoOcorrenciaResponseDTO resposta =
                conclusaoService.cadastrar(dto);

        assertNotNull(resposta);
        assertEquals(StatusOcorrencia.CONCLUIDA, ocorrencia.getStatus());

        verify(repository).save(any(ConclusaoOcorrencia.class));
        verify(ocorrenciaRepository).save(ocorrencia);
        verify(historicoRepository).save(any(HistoricoOcorrencia.class));
        verify(notificacaoEmailService).enviarEmail(
        eq("maria@email.com"),
        eq("Ocorrência concluída - Resolve Aqui"),
        contains("Status: Concluída")
);
    }

    @Test
void deveRejeitarConclusaoQuandoOcorrenciaNaoExiste() {

    when(ocorrenciaRepository.findById(2L))
            .thenReturn(Optional.empty());

    ConclusaoOcorrenciaRequestDTO dto =
            new ConclusaoOcorrenciaRequestDTO(
                    "Serviço concluído.",
                    2L,
                    "Servidor"
            );

    IllegalArgumentException erro = assertThrows(
            IllegalArgumentException.class,
            () -> conclusaoService.cadastrar(dto)
    );

    assertEquals(
            "Ocorrência não encontrada.",
            erro.getMessage()
    );

    verify(repository, never()).save(any(ConclusaoOcorrencia.class));
    verify(historicoRepository, never()).save(any(HistoricoOcorrencia.class));
}

@Test
void deveRejeitarConclusaoDeOcorrenciaJaConcluida() {

    Ocorrencia ocorrencia = new Ocorrencia(
            "Buraco na rua",
            "Problema na pavimentação",
            "Infraestrutura",
            "Centro",
            null,
            null,
            StatusOcorrencia.CONCLUIDA,
            null,
            null
    );

    when(ocorrenciaRepository.findById(3L))
            .thenReturn(Optional.of(ocorrencia));

    when(repository.existsByOcorrencia_Id(3L))
            .thenReturn(true);

    ConclusaoOcorrenciaRequestDTO dto =
            new ConclusaoOcorrenciaRequestDTO(
                    "Serviço concluído.",
                    3L,
                    "Servidor"
            );

    IllegalArgumentException erro = assertThrows(
            IllegalArgumentException.class,
            () -> conclusaoService.cadastrar(dto)
    );

    assertEquals(
            "Esta ocorrência já foi concluída.",
            erro.getMessage()
    );

    verify(repository, never()).save(any(ConclusaoOcorrencia.class));
    verify(ocorrenciaRepository, never()).save(any(Ocorrencia.class));
    verify(historicoRepository, never()).save(any(HistoricoOcorrencia.class));
}

@Test
void deveListarTodasAsConclusoes() {

    Ocorrencia ocorrencia = new Ocorrencia(
            "Buraco na rua",
            "Problema na pavimentação",
            "Infraestrutura",
            "Centro",
            null,
            null,
            StatusOcorrencia.CONCLUIDA,
            null,
            null
    );

    ReflectionTestUtils.setField(ocorrencia, "id", 4L);

    ConclusaoOcorrencia conclusao = new ConclusaoOcorrencia(
            "Buraco reparado com sucesso.",
            java.time.LocalDateTime.now(),
            ocorrencia
    );

    when(repository.findAll())
            .thenReturn(java.util.List.of(conclusao));

    java.util.List<ConclusaoOcorrenciaResponseDTO> resposta =
            conclusaoService.listarTodos();

    assertNotNull(resposta);
    assertEquals(1, resposta.size());

    verify(repository).findAll();
}


}
