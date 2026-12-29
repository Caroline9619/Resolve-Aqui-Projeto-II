
package br.com.resolveaqui.api.service;

import br.com.resolveaqui.api.dto.AnaliseOcorrenciaRequestDTO;
import br.com.resolveaqui.api.dto.AnaliseOcorrenciaResponseDTO;
import br.com.resolveaqui.api.enums.StatusOcorrencia;
import br.com.resolveaqui.api.model.AnaliseOcorrencia;
import br.com.resolveaqui.api.model.HistoricoOcorrencia;
import br.com.resolveaqui.api.model.Ocorrencia;
import br.com.resolveaqui.api.repository.AnaliseOcorrenciaRepository;
import br.com.resolveaqui.api.repository.HistoricoOcorrenciaRepository;
import br.com.resolveaqui.api.repository.OcorrenciaRepository;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AnaliseOcorrenciaServiceTest {

    @Mock
    private AnaliseOcorrenciaRepository repository;

    @Mock
    private OcorrenciaRepository ocorrenciaRepository;

    @Mock
    private HistoricoOcorrenciaRepository historicoRepository;

    @Mock
private NotificacaoEmailService notificacaoEmailService;

    @InjectMocks
    private AnaliseOcorrenciaService analiseService;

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
    void deveCadastrarAnaliseComSucesso() {

        Ocorrencia ocorrencia = new Ocorrencia(
                "Buraco na rua",
                "Buraco causando riscos",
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

        AnaliseOcorrenciaRequestDTO dto =
                new AnaliseOcorrenciaRequestDTO(
                        "Ocorrência analisada",
                        "Análise realizada pelo servidor",
                        1L,
                        null,
                        null,
                        null,
                        null,
                        null
                );

        when(ocorrenciaRepository.findById(1L))
                .thenReturn(Optional.of(ocorrencia));

        when(repository.findByOcorrencia_Id(1L))
                .thenReturn(Optional.empty());

        when(repository.save(any(AnaliseOcorrencia.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        AnaliseOcorrenciaResponseDTO resposta =
                analiseService.cadastrar(dto);

        assertNotNull(resposta);
        assertEquals("Ocorrência analisada", resposta.resultado());
        assertEquals(1L, resposta.ocorrenciaId());
        assertEquals(StatusOcorrencia.EM_ANALISE, ocorrencia.getStatus());

        verify(ocorrenciaRepository).save(ocorrencia);
        verify(historicoRepository).save(any(HistoricoOcorrencia.class));
        verify(repository).save(any(AnaliseOcorrencia.class));
        verify(notificacaoEmailService).enviarEmail(
        eq("maria@email.com"),
        eq("Análise da ocorrência atualizada - Resolve Aqui"),
        contains("Resultado: Ocorrência analisada")
);
    }

    @Test
void deveCadastrarAnaliseComDecisaoResolver() {

    Ocorrencia ocorrencia = new Ocorrencia(
            "Iluminação pública",
            "Poste com lâmpada queimada",
            "Infraestrutura",
            "Centro",
            null,
            null,
            StatusOcorrencia.REGISTRADA,
            null,
            null
    );

    ReflectionTestUtils.setField(ocorrencia, "id", 2L);
    configurarUsuarioDaOcorrencia(ocorrencia);

    AnaliseOcorrenciaRequestDTO dto =
            new AnaliseOcorrenciaRequestDTO(
                    "Análise concluída",
                    "Problema identificado",
                    2L,
                    "Substituir a lâmpada",
                    "João Silva",
                    java.time.LocalDate.now().plusDays(10),
                    "RESOLVER",
                    null
            );

    when(ocorrenciaRepository.findById(2L))
            .thenReturn(Optional.of(ocorrencia));

    when(repository.findByOcorrencia_Id(2L))
            .thenReturn(Optional.empty());

    when(repository.save(any(AnaliseOcorrencia.class)))
            .thenAnswer(invocacao -> invocacao.getArgument(0));

    AnaliseOcorrenciaResponseDTO resposta =
            analiseService.cadastrar(dto);

    assertEquals("RESOLVER", resposta.decisao());
    assertEquals("Substituir a lâmpada", resposta.solucaoServidor());
    assertEquals("João Silva", resposta.profissionalResponsavel());
    assertEquals(StatusOcorrencia.EM_ATENDIMENTO, ocorrencia.getStatus());

    verify(historicoRepository).save(any(HistoricoOcorrencia.class));
    verify(ocorrenciaRepository).save(ocorrencia);
    verify(notificacaoEmailService).enviarEmail(
        eq("maria@email.com"),
        eq("Atualização da ocorrência - Resolve Aqui"),
        contains("Status: Em atendimento")
);
}

@Test
void deveCadastrarAnaliseComDecisaoEncaminhar() {

    Ocorrencia ocorrencia = new Ocorrencia(
            "Falta de água",
            "Moradores estão sem abastecimento",
            "Abastecimento",
            "Centro",
            null,
            null,
            StatusOcorrencia.REGISTRADA,
            null,
            null
    );

    ReflectionTestUtils.setField(ocorrencia, "id", 3L);
    configurarUsuarioDaOcorrencia(ocorrencia);

    AnaliseOcorrenciaRequestDTO dto =
            new AnaliseOcorrenciaRequestDTO(
                    "Análise concluída",
                    "Necessita de avaliação da gestão",
                    3L,
                    "Verificar o abastecimento",
                    "Maria Silva",
                    java.time.LocalDate.now().plusDays(5),
                    "ENCAMINHAR",
                    "A solução depende de decisão da Gestão Municipal."
            );

    when(ocorrenciaRepository.findById(3L))
            .thenReturn(Optional.of(ocorrencia));

    when(repository.findByOcorrencia_Id(3L))
            .thenReturn(Optional.empty());

    when(repository.save(any(AnaliseOcorrencia.class)))
            .thenAnswer(invocacao -> invocacao.getArgument(0));

    AnaliseOcorrenciaResponseDTO resposta =
            analiseService.cadastrar(dto);

    assertEquals("ENCAMINHAR", resposta.decisao());
    assertEquals(
            "A solução depende de decisão da Gestão Municipal.",
            resposta.justificativaEncaminhamento()
    );
    assertEquals(StatusOcorrencia.EM_ANALISE, ocorrencia.getStatus());

    verify(historicoRepository).save(any(HistoricoOcorrencia.class));
    verify(ocorrenciaRepository).save(ocorrencia);
    verify(notificacaoEmailService).enviarEmail(
        eq("maria@email.com"),
        eq("Atualização da ocorrência - Resolve Aqui"),
        contains("Status: Em análise")
);
}

@Test
void deveImpedirDecisaoResolverSemSolucao() {

    Ocorrencia ocorrencia = new Ocorrencia(
            "Buraco na rua",
            "Buraco causando riscos",
            "Infraestrutura",
            "Centro",
            null,
            null,
            StatusOcorrencia.REGISTRADA,
            null,
            null
    );

    ReflectionTestUtils.setField(ocorrencia, "id", 4L);

    AnaliseOcorrenciaRequestDTO dto =
            new AnaliseOcorrenciaRequestDTO(
                    "Análise concluída",
                    "Problema identificado",
                    4L,
                    null,
                    "João Silva",
                    java.time.LocalDate.now().plusDays(5),
                    "RESOLVER",
                    null
            );

    when(ocorrenciaRepository.findById(4L))
            .thenReturn(Optional.of(ocorrencia));

    when(repository.findByOcorrencia_Id(4L))
            .thenReturn(Optional.empty());

    IllegalArgumentException erro = assertThrows(
            IllegalArgumentException.class,
            () -> analiseService.cadastrar(dto)
    );

    assertEquals("Informe a solução do servidor.", erro.getMessage());

    verify(repository, never()).save(any(AnaliseOcorrencia.class));
    verify(ocorrenciaRepository, never()).save(any(Ocorrencia.class));
}

@Test
void deveImpedirDecisaoSemProfissionalResponsavel() {

    Ocorrencia ocorrencia = new Ocorrencia(
            "Iluminação pública",
            "Lâmpada queimada",
            "Infraestrutura",
            "Centro",
            null,
            null,
            StatusOcorrencia.REGISTRADA,
            null,
            null
    );

    ReflectionTestUtils.setField(ocorrencia, "id", 5L);

    AnaliseOcorrenciaRequestDTO dto =
            new AnaliseOcorrenciaRequestDTO(
                    "Análise concluída",
                    "Problema identificado",
                    5L,
                    "Trocar a lâmpada",
                    null,
                    java.time.LocalDate.now().plusDays(5),
                    "RESOLVER",
                    null
            );

    when(ocorrenciaRepository.findById(5L))
            .thenReturn(Optional.of(ocorrencia));

    when(repository.findByOcorrencia_Id(5L))
            .thenReturn(Optional.empty());

    IllegalArgumentException erro = assertThrows(
            IllegalArgumentException.class,
            () -> analiseService.cadastrar(dto)
    );

    assertEquals("Informe o profissional responsável.", erro.getMessage());

    verify(repository, never()).save(any(AnaliseOcorrencia.class));
    verify(ocorrenciaRepository, never()).save(any(Ocorrencia.class));
}

@Test
void deveImpedirDecisaoSemPrazoResolucao() {

    Ocorrencia ocorrencia = new Ocorrencia(
            "Coleta de lixo",
            "Acúmulo de lixo na rua",
            "Limpeza urbana",
            "Centro",
            null,
            null,
            StatusOcorrencia.REGISTRADA,
            null,
            null
    );

    ReflectionTestUtils.setField(ocorrencia, "id", 6L);

    AnaliseOcorrenciaRequestDTO dto =
            new AnaliseOcorrenciaRequestDTO(
                    "Análise concluída",
                    "Problema identificado",
                    6L,
                    "Realizar a coleta",
                    "Maria Silva",
                    null,
                    "RESOLVER",
                    null
            );

    when(ocorrenciaRepository.findById(6L))
            .thenReturn(Optional.of(ocorrencia));

    when(repository.findByOcorrencia_Id(6L))
            .thenReturn(Optional.empty());

    IllegalArgumentException erro = assertThrows(
            IllegalArgumentException.class,
            () -> analiseService.cadastrar(dto)
    );

    assertEquals("Informe o prazo de resolução.", erro.getMessage());

    verify(repository, never()).save(any(AnaliseOcorrencia.class));
    verify(ocorrenciaRepository, never()).save(any(Ocorrencia.class));
}

@Test
void deveImpedirEncaminhamentoSemJustificativa() {

    Ocorrencia ocorrencia = new Ocorrencia(
            "Problema na rede elétrica",
            "Falha no fornecimento de energia",
            "Infraestrutura",
            "Centro",
            null,
            null,
            StatusOcorrencia.REGISTRADA,
            null,
            null
    );

    ReflectionTestUtils.setField(ocorrencia, "id", 7L);

    AnaliseOcorrenciaRequestDTO dto =
            new AnaliseOcorrenciaRequestDTO(
                    "Análise concluída",
                    "Problema identificado",
                    7L,
                    "Verificar a rede elétrica",
                    "João Silva",
                    java.time.LocalDate.now().plusDays(5),
                    "ENCAMINHAR",
                    null
            );

    when(ocorrenciaRepository.findById(7L))
            .thenReturn(Optional.of(ocorrencia));

    when(repository.findByOcorrencia_Id(7L))
            .thenReturn(Optional.empty());

    IllegalArgumentException erro = assertThrows(
            IllegalArgumentException.class,
            () -> analiseService.cadastrar(dto)
    );

    assertEquals(
            "Informe a justificativa para encaminhar à Gestão Municipal.",
            erro.getMessage()
    );

    verify(repository, never()).save(any(AnaliseOcorrencia.class));
    verify(ocorrenciaRepository, never()).save(any(Ocorrencia.class));
}
@Test
void deveImpedirDecisaoInvalida() {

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

    AnaliseOcorrenciaRequestDTO dto =
            new AnaliseOcorrenciaRequestDTO(
                    "Análise concluída",
                    "Problema identificado",
                    8L,
                    "Realizar reparo",
                    "João Silva",
                    java.time.LocalDate.now().plusDays(5),
                    "CANCELAR",
                    null
            );

    when(ocorrenciaRepository.findById(8L))
            .thenReturn(Optional.of(ocorrencia));

    when(repository.findByOcorrencia_Id(8L))
            .thenReturn(Optional.empty());

    IllegalArgumentException erro = assertThrows(
            IllegalArgumentException.class,
            () -> analiseService.cadastrar(dto)
    );

    assertEquals(
            "Decisão inválida. Selecione RESOLVER ou ENCAMINHAR.",
            erro.getMessage()
    );

    verify(repository, never()).save(any(AnaliseOcorrencia.class));
    verify(ocorrenciaRepository, never()).save(any(Ocorrencia.class));
}

@Test
void deveImpedirAnaliseDeOcorrenciaInexistente() {

    AnaliseOcorrenciaRequestDTO dto =
            new AnaliseOcorrenciaRequestDTO(
                    "Análise concluída",
                    "Problema identificado",
                    999L,
                    null,
                    null,
                    null,
                    null,
                    null
            );

    when(ocorrenciaRepository.findById(999L))
            .thenReturn(Optional.empty());

    IllegalArgumentException erro = assertThrows(
            IllegalArgumentException.class,
            () -> analiseService.cadastrar(dto)
    );

    assertEquals("Ocorrência não encontrada.", erro.getMessage());

    verify(repository, never()).save(any(AnaliseOcorrencia.class));
    verify(historicoRepository, never()).save(any(HistoricoOcorrencia.class));
}

@Test
void deveListarTodasAsAnalises() {

    Ocorrencia ocorrencia = new Ocorrencia(
            "Buraco na rua",
            "Problema na via pública",
            "Infraestrutura",
            "Centro",
            null,
            null,
            StatusOcorrencia.EM_ANALISE,
            null,
            null
    );

    ReflectionTestUtils.setField(ocorrencia, "id", 9L);

    AnaliseOcorrencia analise = new AnaliseOcorrencia(
            "Análise realizada",
            "Problema identificado",
            java.time.LocalDateTime.now(),
            ocorrencia
    );

    when(repository.findAll())
            .thenReturn(java.util.List.of(analise));

    java.util.List<AnaliseOcorrenciaResponseDTO> resultado =
            analiseService.listarTodos();

    assertEquals(1, resultado.size());
    assertEquals("Análise realizada", resultado.get(0).resultado());
    assertEquals(9L, resultado.get(0).ocorrenciaId());

    verify(repository).findAll();
}

@Test
void deveAtualizarAnaliseExistente() {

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

    ReflectionTestUtils.setField(ocorrencia, "id", 10L);
    configurarUsuarioDaOcorrencia(ocorrencia);

    AnaliseOcorrencia analiseExistente = new AnaliseOcorrencia(
            "Análise anterior",
            "Observação anterior",
            java.time.LocalDateTime.now().minusDays(1),
            ocorrencia
    );

    AnaliseOcorrenciaRequestDTO dto =
            new AnaliseOcorrenciaRequestDTO(
                    "Análise atualizada",
                    "Nova observação",
                    10L,
                    null,
                    null,
                    null,
                    null,
                    null
            );

    when(ocorrenciaRepository.findById(10L))
            .thenReturn(Optional.of(ocorrencia));

    when(repository.findByOcorrencia_Id(10L))
            .thenReturn(Optional.of(analiseExistente));

    when(repository.save(any(AnaliseOcorrencia.class)))
            .thenAnswer(invocacao -> invocacao.getArgument(0));

    AnaliseOcorrenciaResponseDTO resposta =
            analiseService.cadastrar(dto);

    assertEquals("Análise atualizada", resposta.resultado());
    assertEquals("Nova observação", resposta.observacao());

    verify(repository).save(analiseExistente);
    verify(historicoRepository).save(any(HistoricoOcorrencia.class));
    verify(notificacaoEmailService).enviarEmail(
        eq("maria@email.com"),
        eq("Análise da ocorrência atualizada - Resolve Aqui"),
        contains("Resultado: Análise atualizada")
);
}

@Test
void deveCadastrarAnaliseComDecisaoEmBranco() {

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

    ReflectionTestUtils.setField(ocorrencia, "id", 11L);
    configurarUsuarioDaOcorrencia(ocorrencia);

    AnaliseOcorrenciaRequestDTO dto =
            new AnaliseOcorrenciaRequestDTO(
                    "Análise realizada",
                    "Problema identificado",
                    11L,
                    null,
                    null,
                    null,
                    "   ",
                    null
            );

    when(ocorrenciaRepository.findById(11L))
            .thenReturn(Optional.of(ocorrencia));

    when(repository.findByOcorrencia_Id(11L))
            .thenReturn(Optional.empty());

    when(repository.save(any(AnaliseOcorrencia.class)))
            .thenAnswer(invocacao -> invocacao.getArgument(0));

    AnaliseOcorrenciaResponseDTO resposta =
            analiseService.cadastrar(dto);

    assertNotNull(resposta);
    assertEquals(StatusOcorrencia.EM_ANALISE, ocorrencia.getStatus());

    verify(historicoRepository).save(any(HistoricoOcorrencia.class));
    verify(repository).save(any(AnaliseOcorrencia.class));
    verify(notificacaoEmailService).enviarEmail(
        eq("maria@email.com"),
        eq("Análise da ocorrência atualizada - Resolve Aqui"),
        contains("Resultado: Análise realizada")
);
}

@Test
void deveImpedirDecisaoResolverComSolucaoEmBranco() {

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

    ReflectionTestUtils.setField(ocorrencia, "id", 12L);

    AnaliseOcorrenciaRequestDTO dto =
            new AnaliseOcorrenciaRequestDTO(
                    "Análise concluída",
                    "Problema identificado",
                    12L,
                    "   ",
                    "João Silva",
                    java.time.LocalDate.now().plusDays(5),
                    "RESOLVER",
                    null
            );

    when(ocorrenciaRepository.findById(12L))
            .thenReturn(Optional.of(ocorrencia));

    when(repository.findByOcorrencia_Id(12L))
            .thenReturn(Optional.empty());

    IllegalArgumentException erro = assertThrows(
            IllegalArgumentException.class,
            () -> analiseService.cadastrar(dto)
    );

    assertEquals("Informe a solução do servidor.", erro.getMessage());

    verify(repository, never()).save(any(AnaliseOcorrencia.class));
    verify(ocorrenciaRepository, never()).save(any(Ocorrencia.class));
}

@Test
void deveImpedirDecisaoComProfissionalEmBranco() {

    Ocorrencia ocorrencia = new Ocorrencia(
            "Iluminação pública",
            "Lâmpada queimada",
            "Infraestrutura",
            "Centro",
            null,
            null,
            StatusOcorrencia.REGISTRADA,
            null,
            null
    );

    ReflectionTestUtils.setField(ocorrencia, "id", 13L);

    AnaliseOcorrenciaRequestDTO dto =
            new AnaliseOcorrenciaRequestDTO(
                    "Análise concluída",
                    "Problema identificado",
                    13L,
                    "Trocar a lâmpada",
                    "   ",
                    java.time.LocalDate.now().plusDays(5),
                    "RESOLVER",
                    null
            );

    when(ocorrenciaRepository.findById(13L))
            .thenReturn(Optional.of(ocorrencia));

    when(repository.findByOcorrencia_Id(13L))
            .thenReturn(Optional.empty());

    IllegalArgumentException erro = assertThrows(
            IllegalArgumentException.class,
            () -> analiseService.cadastrar(dto)
    );

    assertEquals("Informe o profissional responsável.", erro.getMessage());

    verify(repository, never()).save(any(AnaliseOcorrencia.class));
    verify(ocorrenciaRepository, never()).save(any(Ocorrencia.class));
}

@Test
void deveImpedirEncaminhamentoComJustificativaEmBranco() {

    Ocorrencia ocorrencia = new Ocorrencia(
            "Problema na rede elétrica",
            "Falha no fornecimento de energia",
            "Infraestrutura",
            "Centro",
            null,
            null,
            StatusOcorrencia.REGISTRADA,
            null,
            null
    );

    ReflectionTestUtils.setField(ocorrencia, "id", 14L);

    AnaliseOcorrenciaRequestDTO dto =
            new AnaliseOcorrenciaRequestDTO(
                    "Análise concluída",
                    "Problema identificado",
                    14L,
                    "Verificar a rede elétrica",
                    "João Silva",
                    java.time.LocalDate.now().plusDays(5),
                    "ENCAMINHAR",
                    "   "
            );

    when(ocorrenciaRepository.findById(14L))
            .thenReturn(Optional.of(ocorrencia));

    when(repository.findByOcorrencia_Id(14L))
            .thenReturn(Optional.empty());

    IllegalArgumentException erro = assertThrows(
            IllegalArgumentException.class,
            () -> analiseService.cadastrar(dto)
    );

    assertEquals(
            "Informe a justificativa para encaminhar à Gestão Municipal.",
            erro.getMessage()
    );

    verify(repository, never()).save(any(AnaliseOcorrencia.class));
    verify(ocorrenciaRepository, never()).save(any(Ocorrencia.class));
}

}
