
package br.com.resolveaqui.api.service;

import br.com.resolveaqui.api.dto.AtendimentoRequestDTO;
import br.com.resolveaqui.api.dto.AtendimentoResponseDTO;
import br.com.resolveaqui.api.enums.StatusOcorrencia;
import br.com.resolveaqui.api.model.Atendimento;
import br.com.resolveaqui.api.model.HistoricoOcorrencia;
import br.com.resolveaqui.api.model.Ocorrencia;
import br.com.resolveaqui.api.repository.AtendimentoRepository;
import br.com.resolveaqui.api.repository.HistoricoOcorrenciaRepository;
import br.com.resolveaqui.api.repository.OcorrenciaRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;

@ExtendWith(MockitoExtension.class)
class AtendimentoServiceTest {

    @Mock
    private AtendimentoRepository repository;

    @Mock
    private OcorrenciaRepository ocorrenciaRepository;

    @Mock
    private HistoricoOcorrenciaRepository historicoRepository;

    @Mock
private NotificacaoEmailService notificacaoEmailService;

    @InjectMocks
    private AtendimentoService atendimentoService;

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
    void deveCadastrarAtendimentoDoServidor() {

        Ocorrencia ocorrencia = new Ocorrencia(
                "Buraco na rua",
                "Problema na via pública",
                "Infraestrutura",
                "Centro",
                null,
                null,
                StatusOcorrencia.REGISTRADA,
                null,
                null
        );

        ReflectionTestUtils.setField(ocorrencia, "id", 1L);
        configurarUsuarioDaOcorrencia(ocorrencia);

        AtendimentoRequestDTO dto = new AtendimentoRequestDTO(
                "Reparo iniciado na via.",
                1L,
                null,
                null,
                null,
                "Servidor"
        );

        when(ocorrenciaRepository.findById(1L))
                .thenReturn(Optional.of(ocorrencia));

        when(repository.save(any(Atendimento.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        AtendimentoResponseDTO resposta =
                atendimentoService.cadastrar(dto);

        assertNotNull(resposta);
        assertEquals(StatusOcorrencia.EM_ATENDIMENTO, ocorrencia.getStatus());

        verify(ocorrenciaRepository).save(ocorrencia);
        verify(historicoRepository).save(any(HistoricoOcorrencia.class));
        verify(repository).save(any(Atendimento.class));
        verify(notificacaoEmailService).enviarEmail(
        eq("maria@email.com"),
        eq("Atendimento iniciado - Resolve Aqui"),
        contains("Status: Em atendimento")
);
    }

    @Test
void deveCadastrarAtendimentoDaGestaoMunicipal() {

    Ocorrencia ocorrencia = new Ocorrencia(
            "Falta de água",
            "Problema no abastecimento",
            "Abastecimento",
            "Centro",
            null,
            null,
            StatusOcorrencia.EM_ANALISE,
            null,
            null
    );

    ReflectionTestUtils.setField(ocorrencia, "id", 2L);
    configurarUsuarioDaOcorrencia(ocorrencia);

    AtendimentoRequestDTO dto = new AtendimentoRequestDTO(
            "Providenciar manutenção na rede.",
            2L,
            "APROVAR",
            "Maria Silva",
            java.time.LocalDate.now().plusDays(10),
            "Gestão Municipal"
    );

    when(ocorrenciaRepository.findById(2L))
            .thenReturn(Optional.of(ocorrencia));

    when(repository.save(any(Atendimento.class)))
            .thenAnswer(invocacao -> invocacao.getArgument(0));

    AtendimentoResponseDTO resposta =
            atendimentoService.cadastrar(dto);

    assertNotNull(resposta);
    assertEquals(StatusOcorrencia.EM_ATENDIMENTO, ocorrencia.getStatus());

    verify(ocorrenciaRepository).save(ocorrencia);
    verify(historicoRepository).save(any(HistoricoOcorrencia.class));
    verify(repository).save(any(Atendimento.class));
    verify(notificacaoEmailService).enviarEmail(
        eq("maria@email.com"),
        eq("Atendimento iniciado - Resolve Aqui"),
        contains("Status: Em atendimento")
);
}

@Test
void deveRejeitarAtendimentoDaGestaoSemTipoDecisao() {

    Ocorrencia ocorrencia = new Ocorrencia(
            "Falta de água",
            "Problema no abastecimento",
            "Abastecimento",
            "Centro",
            null,
            null,
            StatusOcorrencia.EM_ANALISE,
            null,
            null
    );

    when(ocorrenciaRepository.findById(3L))
            .thenReturn(Optional.of(ocorrencia));

    AtendimentoRequestDTO dto = new AtendimentoRequestDTO(
            "Providenciar manutenção.",
            3L,
            null,
            "Maria Silva",
            java.time.LocalDate.now().plusDays(10),
            "Gestão Municipal"
    );

    IllegalArgumentException erro = assertThrows(
            IllegalArgumentException.class,
            () -> atendimentoService.cadastrar(dto)
    );

    assertEquals(
            "Informe o tipo de decisão da Gestão Municipal.",
            erro.getMessage()
    );

    verify(repository, never()).save(any(Atendimento.class));
}

@Test
void deveRejeitarAtendimentoDaGestaoSemProfissionalResponsavel() {

    Ocorrencia ocorrencia = new Ocorrencia(
            "Falta de água",
            "Problema no abastecimento",
            "Abastecimento",
            "Centro",
            null,
            null,
            StatusOcorrencia.EM_ANALISE,
            null,
            null
    );

    when(ocorrenciaRepository.findById(4L))
            .thenReturn(Optional.of(ocorrencia));

    AtendimentoRequestDTO dto = new AtendimentoRequestDTO(
            "Providenciar manutenção.",
            4L,
            "APROVAR",
            " ",
            java.time.LocalDate.now().plusDays(10),
            "Gestão Municipal"
    );

    IllegalArgumentException erro = assertThrows(
            IllegalArgumentException.class,
            () -> atendimentoService.cadastrar(dto)
    );

    assertEquals(
            "Informe o profissional responsável.",
            erro.getMessage()
    );

    verify(repository, never()).save(any(Atendimento.class));
}

@Test
void deveRejeitarAtendimentoDaGestaoSemPrazoResolucao() {

    Ocorrencia ocorrencia = new Ocorrencia(
            "Falta de água",
            "Problema no abastecimento",
            "Abastecimento",
            "Centro",
            null,
            null,
            StatusOcorrencia.EM_ANALISE,
            null,
            null
    );

    when(ocorrenciaRepository.findById(5L))
            .thenReturn(Optional.of(ocorrencia));

    AtendimentoRequestDTO dto = new AtendimentoRequestDTO(
            "Providenciar manutenção.",
            5L,
            "APROVAR",
            "Maria Silva",
            null,
            "Gestão Municipal"
    );

    IllegalArgumentException erro = assertThrows(
            IllegalArgumentException.class,
            () -> atendimentoService.cadastrar(dto)
    );

    assertEquals(
            "Informe o prazo de resolução.",
            erro.getMessage()
    );

    verify(repository, never()).save(any(Atendimento.class));
}

@Test
void deveRejeitarAtendimentoQuandoOcorrenciaNaoExiste() {

    when(ocorrenciaRepository.findById(6L))
            .thenReturn(Optional.empty());

    AtendimentoRequestDTO dto = new AtendimentoRequestDTO(
            "Providenciar manutenção.",
            6L,
            null,
            null,
            null,
            "Servidor"
    );

    IllegalArgumentException erro = assertThrows(
            IllegalArgumentException.class,
            () -> atendimentoService.cadastrar(dto)
    );

    assertEquals(
            "Ocorrência não encontrada.",
            erro.getMessage()
    );

    verify(repository, never()).save(any(Atendimento.class));
    verify(historicoRepository, never()).save(any(HistoricoOcorrencia.class));
}

@Test
void deveListarTodosOsAtendimentos() {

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

    ReflectionTestUtils.setField(ocorrencia, "id", 7L);

    Atendimento atendimento = new Atendimento(
            "Reparo iniciado na via.",
            java.time.LocalDateTime.now(),
            ocorrencia
    );

    when(repository.findAll())
            .thenReturn(List.of(atendimento));

    List<AtendimentoResponseDTO> resposta =
            atendimentoService.listarTodos();

    assertNotNull(resposta);
    assertEquals(1, resposta.size());

    verify(repository).findAll();
}

@Test
void deveCadastrarAtendimentoQuandoRegistradoPorForNulo() {

    Ocorrencia ocorrencia = new Ocorrencia(
            "Buraco na rua",
            "Problema na via pública",
            "Infraestrutura",
            "Centro",
            null,
            null,
            StatusOcorrencia.REGISTRADA,
            null,
            null
    );

    ReflectionTestUtils.setField(ocorrencia, "id", 8L);
    configurarUsuarioDaOcorrencia(ocorrencia);

    AtendimentoRequestDTO dto = new AtendimentoRequestDTO(
            "Reparo iniciado na via.",
            8L,
            null,
            null,
            null,
            null
    );

    when(ocorrenciaRepository.findById(8L))
            .thenReturn(Optional.of(ocorrencia));

    when(repository.save(any(Atendimento.class)))
            .thenAnswer(invocacao -> invocacao.getArgument(0));

    AtendimentoResponseDTO resposta =
            atendimentoService.cadastrar(dto);

    assertNotNull(resposta);
    assertEquals(StatusOcorrencia.EM_ATENDIMENTO, ocorrencia.getStatus());

    verify(repository).save(any(Atendimento.class));
    verify(historicoRepository).save(any(HistoricoOcorrencia.class));
    verify(notificacaoEmailService).enviarEmail(
        eq("maria@email.com"),
        eq("Atendimento iniciado - Resolve Aqui"),
        contains("Status: Em atendimento")
);
}

@Test
void deveRejeitarAtendimentoDaGestaoComTipoDecisaoEmBranco() {

    Ocorrencia ocorrencia = new Ocorrencia(
            "Falta de água",
            "Problema no abastecimento",
            "Abastecimento",
            "Centro",
            null,
            null,
            StatusOcorrencia.EM_ANALISE,
            null,
            null
    );

    when(ocorrenciaRepository.findById(9L))
            .thenReturn(Optional.of(ocorrencia));

    AtendimentoRequestDTO dto = new AtendimentoRequestDTO(
            "Providenciar manutenção.",
            9L,
            "   ",
            "Maria Silva",
            java.time.LocalDate.now().plusDays(10),
            "Gestão Municipal"
    );

    IllegalArgumentException erro = assertThrows(
            IllegalArgumentException.class,
            () -> atendimentoService.cadastrar(dto)
    );

    assertEquals(
            "Informe o tipo de decisão da Gestão Municipal.",
            erro.getMessage()
    );

    verify(repository, never()).save(any(Atendimento.class));
}

@Test
void deveRejeitarAtendimentoDaGestaoComProfissionalNulo() {

    Ocorrencia ocorrencia = new Ocorrencia(
            "Falta de água",
            "Problema no abastecimento",
            "Abastecimento",
            "Centro",
            null,
            null,
            StatusOcorrencia.EM_ANALISE,
            null,
            null
    );

    when(ocorrenciaRepository.findById(10L))
            .thenReturn(Optional.of(ocorrencia));

    AtendimentoRequestDTO dto = new AtendimentoRequestDTO(
            "Providenciar manutenção.",
            10L,
            "APROVAR",
            null,
            java.time.LocalDate.now().plusDays(10),
            "Gestão Municipal"
    );

    IllegalArgumentException erro = assertThrows(
            IllegalArgumentException.class,
            () -> atendimentoService.cadastrar(dto)
    );

    assertEquals(
            "Informe o profissional responsável.",
            erro.getMessage()
    );

    verify(repository, never()).save(any(Atendimento.class));
}

}
