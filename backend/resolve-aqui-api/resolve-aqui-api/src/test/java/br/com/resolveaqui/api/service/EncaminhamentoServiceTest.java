
package br.com.resolveaqui.api.service;

import br.com.resolveaqui.api.dto.EncaminhamentoRequestDTO;
import br.com.resolveaqui.api.dto.EncaminhamentoResponseDTO;
import br.com.resolveaqui.api.enums.StatusOcorrencia;
import br.com.resolveaqui.api.model.Encaminhamento;
import br.com.resolveaqui.api.model.HistoricoOcorrencia;
import br.com.resolveaqui.api.model.Ocorrencia;
import br.com.resolveaqui.api.model.Orgao;
import br.com.resolveaqui.api.repository.EncaminhamentoRepository;
import br.com.resolveaqui.api.repository.HistoricoOcorrenciaRepository;
import br.com.resolveaqui.api.repository.OcorrenciaRepository;
import br.com.resolveaqui.api.repository.OrgaoRepository;
import br.com.resolveaqui.api.dto.EncaminhamentoResponseDTO; 

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.List;


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;

@ExtendWith(MockitoExtension.class)
class EncaminhamentoServiceTest {

    @Mock
    private EncaminhamentoRepository repository;

    @Mock
    private OcorrenciaRepository ocorrenciaRepository;

    @Mock
    private OrgaoRepository orgaoRepository;

    @Mock
    private HistoricoOcorrenciaRepository historicoRepository;

    @Mock
private NotificacaoEmailService notificacaoEmailService;

    @InjectMocks
    private EncaminhamentoService encaminhamentoService;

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
    void deveCadastrarEncaminhamentoComSucesso() {

        Ocorrencia ocorrencia = new Ocorrencia(
                "Buraco na rua",
                "Problema na pavimentação",
                "Infraestrutura",
                "Centro",
                null,
                null,
                StatusOcorrencia.EM_ANALISE,
                null,
                null
        );

        ReflectionTestUtils.setField(ocorrencia, "id", 1L);
        configurarUsuarioDaOcorrencia(ocorrencia);

        Orgao orgao = new Orgao();
        ReflectionTestUtils.setField(orgao, "id", 1L);
        orgao.setNome("Secretaria de Obras");

        EncaminhamentoRequestDTO dto =
                new EncaminhamentoRequestDTO(
                        "Encaminhar para avaliação técnica.",
                        1L,
                        1L
                );

        when(ocorrenciaRepository.findById(1L))
                .thenReturn(Optional.of(ocorrencia));

        when(orgaoRepository.findById(1L))
                .thenReturn(Optional.of(orgao));

        when(repository.save(any(Encaminhamento.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        EncaminhamentoResponseDTO resposta =
                encaminhamentoService.cadastrar(dto);

        assertNotNull(resposta);
        assertEquals(StatusOcorrencia.ENCAMINHADA, ocorrencia.getStatus());

        verify(repository).save(any(Encaminhamento.class));
        verify(ocorrenciaRepository).save(ocorrencia);
        verify(historicoRepository).save(any(HistoricoOcorrencia.class));
        verify(notificacaoEmailService).enviarEmail(
        eq("maria@email.com"),
        eq("Ocorrência encaminhada - Resolve Aqui"),
        contains("Status: Encaminhada")
);
    }

    @Test
void deveRejeitarEncaminhamentoQuandoOcorrenciaNaoExiste() {

    when(ocorrenciaRepository.findById(2L))
            .thenReturn(Optional.empty());

    EncaminhamentoRequestDTO dto =
            new EncaminhamentoRequestDTO(
                    "Encaminhar para avaliação.",
                    2L,
                    1L
            );

    IllegalArgumentException erro = assertThrows(
            IllegalArgumentException.class,
            () -> encaminhamentoService.cadastrar(dto)
    );

    assertEquals(
            "Ocorrência não encontrada.",
            erro.getMessage()
    );

    verify(repository, never()).save(any(Encaminhamento.class));
    verify(historicoRepository, never()).save(any(HistoricoOcorrencia.class));
}

@Test
void deveRejeitarEncaminhamentoQuandoOrgaoNaoExiste() {

    Ocorrencia ocorrencia = new Ocorrencia();
    ReflectionTestUtils.setField(ocorrencia, "id", 3L);

    when(ocorrenciaRepository.findById(3L))
            .thenReturn(Optional.of(ocorrencia));

    when(orgaoRepository.findById(2L))
            .thenReturn(Optional.empty());

    EncaminhamentoRequestDTO dto =
            new EncaminhamentoRequestDTO(
                    "Encaminhar para avaliação.",
                    3L,
                    2L
            );

    IllegalArgumentException erro = assertThrows(
            IllegalArgumentException.class,
            () -> encaminhamentoService.cadastrar(dto)
    );

    assertEquals(
            "Órgão não encontrado.",
            erro.getMessage()
    );

    verify(repository, never()).save(any(Encaminhamento.class));
    verify(historicoRepository, never()).save(any(HistoricoOcorrencia.class));
}

@Test
void deveListarTodosOsEncaminhamentos() {

    Ocorrencia ocorrencia = new Ocorrencia();
    ReflectionTestUtils.setField(ocorrencia, "id", 1L);

    Orgao orgao = new Orgao();
    ReflectionTestUtils.setField(orgao, "id", 1L);
    orgao.setNome("Secretaria de Obras");

    Encaminhamento encaminhamento = new Encaminhamento(
            "Encaminhar para avaliação técnica.",
            LocalDateTime.now(),
            ocorrencia,
            orgao
    );

    when(repository.findAll())
            .thenReturn(List.of(encaminhamento));

    List<EncaminhamentoResponseDTO> resultado =
            encaminhamentoService.listarTodos();

    assertEquals(1, resultado.size());

    verify(repository).findAll();
}
}