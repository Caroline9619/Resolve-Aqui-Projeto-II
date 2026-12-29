
package br.com.resolveaqui.api.service;

import br.com.resolveaqui.api.dto.OcorrenciaRequestDTO;
import br.com.resolveaqui.api.dto.OcorrenciaResponseDTO;
import br.com.resolveaqui.api.enums.Prioridade;
import br.com.resolveaqui.api.enums.StatusOcorrencia;
import br.com.resolveaqui.api.model.Ocorrencia;
import br.com.resolveaqui.api.model.Usuario;
import br.com.resolveaqui.api.repository.OcorrenciaRepository;
import br.com.resolveaqui.api.repository.OrgaoRepository;
import br.com.resolveaqui.api.repository.UsuarioRepository;
import br.com.resolveaqui.api.repository.HistoricoOcorrenciaRepository;
import br.com.resolveaqui.api.model.Orgao;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;

class OcorrenciaServiceTest {

    private OcorrenciaRepository repository;
    private UsuarioRepository usuarioRepository;
    private OrgaoRepository orgaoRepository;
    private HistoricoOcorrenciaRepository historicoRepository;
    private OcorrenciaService service;
    private NotificacaoEmailService notificacaoEmailService;

    private Usuario usuario;

    @BeforeEach
    void configurar() {

        repository = mock(OcorrenciaRepository.class);
        usuarioRepository = mock(UsuarioRepository.class);
        orgaoRepository = mock(OrgaoRepository.class);
        historicoRepository = mock(HistoricoOcorrenciaRepository.class);
        notificacaoEmailService = mock(NotificacaoEmailService.class);

        service = new OcorrenciaService(
        repository,
        usuarioRepository,
        orgaoRepository,
        historicoRepository,
        notificacaoEmailService
);

        usuario = new Usuario(
                "Maria Silva",
                "maria@email.com",
                "123.456.789-00",
                "86999999999",
                "senha-criptografada"
        );

        ReflectionTestUtils.setField(usuario, "id", 1L);
    }

    @AfterEach
    void limparAutenticacao() {
        SecurityContextHolder.clearContext();
    }

    private OcorrenciaRequestDTO criarDTO() {

        return new OcorrenciaRequestDTO(
                "Buraco na rua",
                "Existe um buraco na via pública.",
                "Infraestrutura",
                "Rua de Teste, Centro",
                null,
                "MEDIA",
                null
        );
    }

    private void autenticarUsuario() {

        Authentication autenticacao = mock(Authentication.class);

        when(autenticacao.isAuthenticated()).thenReturn(true);
        when(autenticacao.getPrincipal()).thenReturn(usuario);

        SecurityContextHolder.getContext()
                .setAuthentication(autenticacao);
    }

    @Test
    void naoDeveCadastrarOcorrenciaSemAutenticacao() {

        SecurityContextHolder.clearContext();

        assertThrows(
                IllegalArgumentException.class,
                () -> service.cadastrar(criarDTO())
        );

        verify(repository, never()).save(any());
    }

    @Test
    void naoDeveCadastrarOcorrenciaComUsuarioInexistente() {

        autenticarUsuario();

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> service.cadastrar(criarDTO())
        );

        verify(repository, never()).save(any());
    }

    @Test
    void naoDeveCadastrarOcorrenciaDuplicadaAtiva() {

        autenticarUsuario();

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        Ocorrencia existente = new Ocorrencia(
                "Buraco na rua",
                "Descrição anterior",
                "Infraestrutura",
                "Rua de Teste, Centro",
                null,
                Prioridade.MEDIA,
                StatusOcorrencia.REGISTRADA,
                usuario,
                null
        );

        when(repository
                .findByCategoriaIgnoreCaseAndLocalizacaoContainingIgnoreCase(
                        "Infraestrutura",
                        "Rua de Teste, Centro"
                ))
                .thenReturn(List.of(existente));

        assertThrows(
                IllegalArgumentException.class,
                () -> service.cadastrar(criarDTO())
        );

        verify(repository, never()).save(any());
    }

    @Test
    void deveCadastrarOcorrenciaComSucesso() {

        autenticarUsuario();

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        when(repository
                .findByCategoriaIgnoreCaseAndLocalizacaoContainingIgnoreCase(
                        "Infraestrutura",
                        "Rua de Teste, Centro"
                ))
                .thenReturn(List.of());

        when(repository.save(any(Ocorrencia.class)))
                .thenAnswer(invocacao -> {

                    Ocorrencia ocorrencia = invocacao.getArgument(0);

                    if (ocorrencia.getId() == null) {
                        ocorrencia.setId(1L);
                    }

                    if (ocorrencia.getDataRegistro() == null) {
                        ocorrencia.setDataRegistro(LocalDateTime.now());
                    }

                    return ocorrencia;
                });

        OcorrenciaResponseDTO resultado =
                service.cadastrar(criarDTO());

        assertNotNull(resultado);
        assertEquals("Buraco na rua", resultado.titulo());
        assertEquals(StatusOcorrencia.REGISTRADA, resultado.status());
        assertNotNull(resultado.protocolo());
        assertTrue(resultado.protocolo().matches("RA-\\d{4}-000001"));

        verify(repository, times(2)).save(any(Ocorrencia.class));
        verify(historicoRepository).save(any());
        verify(notificacaoEmailService).enviarEmail(
        eq("maria@email.com"),
        eq("Ocorrência registrada - Resolve Aqui"),
        contains("Protocolo: " + resultado.protocolo())
);
    }

    @Test
    void deveListarTodasAsOcorrencias() {

        when(repository.findAll()).thenReturn(List.of());

        List<OcorrenciaResponseDTO> resultado =
                service.listarTodos();

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());

        verify(repository).findAll();
    }

    @Test
    void naoDeveListarMinhasOcorrenciasSemAutenticacao() {

        SecurityContextHolder.clearContext();

        assertThrows(
                IllegalArgumentException.class,
                () -> service.listarMinhas()
        );

        verify(repository, never()).findByUsuarioId(any());
    }

    @Test
    void deveListarSomenteAsOcorrenciasDoUsuarioAutenticado() {

        autenticarUsuario();

        when(repository.findByUsuarioId(1L))
                .thenReturn(List.of());

        List<OcorrenciaResponseDTO> resultado =
                service.listarMinhas();

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());

        verify(repository).findByUsuarioId(1L);
    }

    @Test
void devePermitirNovoCadastroQuandoOcorrenciaSemelhanteEstiverConcluida() {

    autenticarUsuario();

    when(usuarioRepository.findById(1L))
            .thenReturn(Optional.of(usuario));

    Ocorrencia existente = new Ocorrencia(
            "Buraco na rua",
            "Descrição anterior",
            "Infraestrutura",
            "Rua de Teste, Centro",
            null,
            Prioridade.MEDIA,
            StatusOcorrencia.CONCLUIDA,
            usuario,
            null
    );

    when(repository
            .findByCategoriaIgnoreCaseAndLocalizacaoContainingIgnoreCase(
                    "Infraestrutura",
                    "Rua de Teste, Centro"
            ))
            .thenReturn(List.of(existente));

    when(repository.save(any(Ocorrencia.class)))
            .thenAnswer(invocacao -> {

                Ocorrencia ocorrencia = invocacao.getArgument(0);

                if (ocorrencia.getId() == null) {
                    ocorrencia.setId(2L);
                }

                if (ocorrencia.getDataRegistro() == null) {
                    ocorrencia.setDataRegistro(LocalDateTime.now());
                }

                return ocorrencia;
            });

    OcorrenciaResponseDTO resultado = service.cadastrar(criarDTO());

    assertNotNull(resultado);
    assertEquals("Buraco na rua", resultado.titulo());

    verify(repository, times(2)).save(any(Ocorrencia.class));
    verify(historicoRepository).save(any());
}

@Test
void naoDeveCadastrarOcorrenciaComTituloIgualAposNormalizacao() {

    autenticarUsuario();

    when(usuarioRepository.findById(1L))
            .thenReturn(Optional.of(usuario));

    Ocorrencia existente = new Ocorrencia(
            "  BURACO   NA RUA  ",
            "Descrição anterior",
            "Infraestrutura",
            "Rua de Teste, Centro",
            null,
            Prioridade.MEDIA,
            StatusOcorrencia.REGISTRADA,
            usuario,
            null
    );

    when(repository
            .findByCategoriaIgnoreCaseAndLocalizacaoContainingIgnoreCase(
                    "Infraestrutura",
                    "Rua de Teste, Centro"
            ))
            .thenReturn(List.of(existente));

    assertThrows(
            IllegalArgumentException.class,
            () -> service.cadastrar(criarDTO())
    );

    verify(repository, never()).save(any(Ocorrencia.class));
}

@Test
void naoDeveCadastrarOcorrenciaComOrgaoInexistente() {

    autenticarUsuario();

    when(usuarioRepository.findById(1L))
            .thenReturn(Optional.of(usuario));

    when(repository
            .findByCategoriaIgnoreCaseAndLocalizacaoContainingIgnoreCase(
                    "Infraestrutura",
                    "Rua de Teste, Centro"
            ))
            .thenReturn(List.of());

    when(orgaoRepository.findById(99L))
            .thenReturn(Optional.empty());

    OcorrenciaRequestDTO dto = new OcorrenciaRequestDTO(
            "Buraco na rua",
            "Existe um buraco na via pública.",
            "Infraestrutura",
            "Rua de Teste, Centro",
            null,
            "MEDIA",
            99L
    );

    assertThrows(
            IllegalArgumentException.class,
            () -> service.cadastrar(dto)
    );

    verify(repository, never()).save(any(Ocorrencia.class));
    verify(historicoRepository, never()).save(any());
}

@Test
void deveCadastrarOcorrenciaComOrgaoExistente() {

    autenticarUsuario();

    when(usuarioRepository.findById(1L))
            .thenReturn(Optional.of(usuario));

    when(repository
            .findByCategoriaIgnoreCaseAndLocalizacaoContainingIgnoreCase(
                    "Infraestrutura",
                    "Rua de Teste, Centro"
            ))
            .thenReturn(List.of());

    Orgao orgao = new Orgao();
    ReflectionTestUtils.setField(orgao, "id", 1L);

    when(orgaoRepository.findById(1L))
            .thenReturn(Optional.of(orgao));

    OcorrenciaRequestDTO dto = new OcorrenciaRequestDTO(
            "Buraco na rua",
            "Existe um buraco na via pública.",
            "Infraestrutura",
            "Rua de Teste, Centro",
            null,
            "MEDIA",
            1L
    );

    when(repository.save(any(Ocorrencia.class)))
            .thenAnswer(invocacao -> {

                Ocorrencia ocorrencia = invocacao.getArgument(0);

                if (ocorrencia.getId() == null) {
                    ocorrencia.setId(3L);
                }

                if (ocorrencia.getDataRegistro() == null) {
                    ocorrencia.setDataRegistro(LocalDateTime.now());
                }

                return ocorrencia;
            });

    OcorrenciaResponseDTO resultado = service.cadastrar(dto);

    assertNotNull(resultado);
    assertEquals("Buraco na rua", resultado.titulo());

    verify(orgaoRepository).findById(1L);
    verify(repository, times(2)).save(any(Ocorrencia.class));
    verify(historicoRepository).save(any());
}

@Test
void devePermitirCadastroQuandoOcorrenciaExistentePossuiTituloNulo() {

    autenticarUsuario();

    when(usuarioRepository.findById(1L))
            .thenReturn(Optional.of(usuario));

    Ocorrencia existente = new Ocorrencia(
            null,
            "Descrição anterior",
            "Infraestrutura",
            "Rua de Teste, Centro",
            null,
            Prioridade.MEDIA,
            StatusOcorrencia.REGISTRADA,
            usuario,
            null
    );

    when(repository
            .findByCategoriaIgnoreCaseAndLocalizacaoContainingIgnoreCase(
                    "Infraestrutura",
                    "Rua de Teste, Centro"
            ))
            .thenReturn(List.of(existente));

    when(repository.save(any(Ocorrencia.class)))
            .thenAnswer(invocacao -> {

                Ocorrencia ocorrencia = invocacao.getArgument(0);

                if (ocorrencia.getId() == null) {
                    ocorrencia.setId(4L);
                }

                if (ocorrencia.getDataRegistro() == null) {
                    ocorrencia.setDataRegistro(LocalDateTime.now());
                }

                return ocorrencia;
            });

    OcorrenciaResponseDTO resultado = service.cadastrar(criarDTO());

    assertNotNull(resultado);
    assertEquals("Buraco na rua", resultado.titulo());

    verify(repository, times(2)).save(any(Ocorrencia.class));
}

@Test
void naoDeveListarMinhasOcorrenciasComAutenticacaoNaoAutenticada() {

    Authentication autenticacao = mock(Authentication.class);

    when(autenticacao.isAuthenticated()).thenReturn(false);

    SecurityContextHolder.getContext()
            .setAuthentication(autenticacao);

    assertThrows(
            IllegalArgumentException.class,
            () -> service.listarMinhas()
    );

    verify(repository, never()).findByUsuarioId(any());
}

@Test
void naoDeveCadastrarOcorrenciaComAutenticacaoNaoAutenticada() {

    Authentication autenticacao = mock(Authentication.class);

    when(autenticacao.isAuthenticated()).thenReturn(false);

    SecurityContextHolder.getContext()
            .setAuthentication(autenticacao);

    assertThrows(
            IllegalArgumentException.class,
            () -> service.cadastrar(criarDTO())
    );

    verify(usuarioRepository, never()).findById(any());
    verify(repository, never()).save(any(Ocorrencia.class));
}

@Test
void naoDeveListarMinhasOcorrenciasComPrincipalInvalido() {

    Authentication autenticacao = mock(Authentication.class);

    when(autenticacao.isAuthenticated()).thenReturn(true);
    when(autenticacao.getPrincipal()).thenReturn("usuario-teste");

    SecurityContextHolder.getContext()
            .setAuthentication(autenticacao);

    assertThrows(
            IllegalArgumentException.class,
            () -> service.listarMinhas()
    );

    verify(repository, never()).findByUsuarioId(any());
}

@Test
void naoDeveCadastrarOcorrenciaComPrincipalInvalido() {
    Authentication autenticacao = mock(Authentication.class);

    when(autenticacao.isAuthenticated()).thenReturn(true);
    when(autenticacao.getPrincipal()).thenReturn("usuario-teste");

    SecurityContextHolder.getContext().setAuthentication(autenticacao);

    assertThrows(
            IllegalArgumentException.class,
            () -> service.cadastrar(criarDTO())
    );

    verify(usuarioRepository, never()).findById(any());
    verify(repository, never()).save(any(Ocorrencia.class));
}

}
