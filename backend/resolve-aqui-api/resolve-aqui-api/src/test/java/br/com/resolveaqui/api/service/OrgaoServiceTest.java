
package br.com.resolveaqui.api.service;

import br.com.resolveaqui.api.dto.OrgaoRequestDTO;
import br.com.resolveaqui.api.dto.OrgaoResponseDTO;
import br.com.resolveaqui.api.model.Orgao;
import br.com.resolveaqui.api.repository.OrgaoRepository;
import br.com.resolveaqui.api.repository.EncaminhamentoRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrgaoServiceTest {

    @Mock
    private OrgaoRepository repository;

    @Mock
    private EncaminhamentoRepository encaminhamentoRepository;

    @InjectMocks
    private OrgaoService orgaoService;

    private OrgaoRequestDTO criarDTO() {
        return new OrgaoRequestDTO(
                "Polícia Militar",
                "Segurança Pública",
                "Atendimento de ocorrências",
                "João Silva",
                "86999999999",
                "policia@teste.com",
                "Rua Central, Centro"
        );
    }

    @Test
    void deveCadastrarOrgaoComSucesso() {

        OrgaoRequestDTO dto = criarDTO();

        when(repository.save(any(Orgao.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        OrgaoResponseDTO resposta = orgaoService.cadastrar(dto);

        assertNotNull(resposta);
        assertEquals("Polícia Militar", resposta.nome());
        assertEquals("Segurança Pública", resposta.secretaria());
        assertEquals("João Silva", resposta.responsavel());

        verify(repository).save(any(Orgao.class));
    }

    @Test
void deveListarTodosOsOrgaos() {

    Orgao orgao = new Orgao(
            "Corpo de Bombeiros",
            "Segurança Pública",
            "Atendimento de emergências"
    );

    when(repository.findAll()).thenReturn(List.of(orgao));

    List<OrgaoResponseDTO> resposta = orgaoService.listarTodos();

    assertEquals(1, resposta.size());
    assertEquals("Corpo de Bombeiros", resposta.get(0).nome());
    assertEquals("Segurança Pública", resposta.get(0).secretaria());

    verify(repository).findAll();
}

@Test
void deveEditarOrgaoComSucesso() {

    Orgao orgao = new Orgao(
            "Polícia Militar",
            "Segurança Pública",
            "Descrição antiga"
    );

    when(repository.findById(1L)).thenReturn(Optional.of(orgao));

    when(repository.save(any(Orgao.class)))
            .thenAnswer(invocacao -> invocacao.getArgument(0));

    OrgaoRequestDTO dto = new OrgaoRequestDTO(
            "Polícia Civil",
            "Segurança Pública",
            "Nova descrição",
            "Maria Silva",
            "86988888888",
            "policiacivil@teste.com",
            "Avenida Central"
    );

    OrgaoResponseDTO resposta = orgaoService.editar(1L, dto);

    assertEquals("Polícia Civil", resposta.nome());
    assertEquals("Nova descrição", resposta.descricao());
    assertEquals("Maria Silva", resposta.responsavel());

    verify(repository).findById(1L);
    verify(repository).save(orgao);
}

@Test
void naoDeveEditarOrgaoInexistente() {

    when(repository.findById(99L)).thenReturn(Optional.empty());

    OrgaoRequestDTO dto = criarDTO();

    IllegalArgumentException excecao = assertThrows(
            IllegalArgumentException.class,
            () -> orgaoService.editar(99L, dto)
    );

    assertEquals("Instituição não encontrada.", excecao.getMessage());

    verify(repository).findById(99L);
    verify(repository, never()).save(any(Orgao.class));
}

@Test
void deveExcluirOrgaoSemEncaminhamentos() {

    Orgao orgao = new Orgao(
            "Corpo de Bombeiros",
            "Segurança Pública",
            "Atendimento de emergências"
    );

    when(repository.findById(1L)).thenReturn(Optional.of(orgao));
    when(encaminhamentoRepository.existsByOrgao_Id(1L)).thenReturn(false);

    assertDoesNotThrow(() -> orgaoService.excluir(1L));

    verify(repository).findById(1L);
    verify(encaminhamentoRepository).existsByOrgao_Id(1L);
    verify(repository).delete(orgao);
}

@Test
void naoDeveExcluirOrgaoComEncaminhamentos() {

    Orgao orgao = new Orgao(
            "Companhia de Energia",
            "Serviços Públicos",
            "Distribuição de energia"
    );

    when(repository.findById(1L)).thenReturn(Optional.of(orgao));
    when(encaminhamentoRepository.existsByOrgao_Id(1L)).thenReturn(true);

    IllegalArgumentException excecao = assertThrows(
            IllegalArgumentException.class,
            () -> orgaoService.excluir(1L)
    );

    assertEquals(
            "Esta instituição já possui encaminhamentos registrados e não pode ser excluída.",
            excecao.getMessage()
    );

    verify(repository, never()).delete(any(Orgao.class));
}

@Test
void naoDeveExcluirOrgaoInexistente() {

    when(repository.findById(99L)).thenReturn(Optional.empty());

    IllegalArgumentException excecao = assertThrows(
            IllegalArgumentException.class,
            () -> orgaoService.excluir(99L)
    );

    assertEquals("Instituição não encontrada.", excecao.getMessage());

    verify(encaminhamentoRepository, never()).existsByOrgao_Id(anyLong());
    verify(repository, never()).delete(any(Orgao.class));
}
}
