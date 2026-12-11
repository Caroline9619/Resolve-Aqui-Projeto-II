
package br.com.resolveaqui.api.service;

import br.com.resolveaqui.api.dto.UsuarioInternoRequestDTO;
import br.com.resolveaqui.api.dto.UsuarioRequestDTO;
import br.com.resolveaqui.api.model.PerfilUsuario;
import br.com.resolveaqui.api.model.Usuario;
import br.com.resolveaqui.api.repository.UsuarioRepository;
import br.com.resolveaqui.api.repository.SolicitacaoExclusaoRepository;
import br.com.resolveaqui.api.security.JwtService;
import br.com.resolveaqui.api.dto.UsuarioInicialGestorRequestDTO;
import br.com.resolveaqui.api.dto.LoginRequestDTO;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UsuarioServiceTest {

    private UsuarioRepository repository;
    private PasswordEncoder passwordEncoder;
    private JwtService jwtService;
    private SolicitacaoExclusaoRepository solicitacaoExclusaoRepository;

    private UsuarioService usuarioService;

    @BeforeEach
    void configurar() {

        repository = mock(UsuarioRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        jwtService = mock(JwtService.class);
        solicitacaoExclusaoRepository =
                mock(SolicitacaoExclusaoRepository.class);

        usuarioService = new UsuarioService(
                repository,
                passwordEncoder,
                jwtService,
                solicitacaoExclusaoRepository
        );

        ReflectionTestUtils.setField(
        usuarioService,
        "chaveCadastroInicial",
        "CHAVE-TESTE-123"
);
    }

    @Test
    void deveCadastrarCidadaoComSucesso() {

        UsuarioRequestDTO dto = new UsuarioRequestDTO(
                "Maria Silva",
                "maria@email.com",
                "123.456.789-00",
                "86999999999",
                "Senha123!"
        );

        when(repository.existsByEmail(dto.email())).thenReturn(false);
        when(repository.existsByCpf(dto.cpf())).thenReturn(false);

        when(passwordEncoder.encode(dto.senha()))
                .thenReturn("senha-criptografada");

        when(repository.save(any(Usuario.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        var resultado = usuarioService.cadastrar(dto);

        assertNotNull(resultado);
        assertEquals("Maria Silva", resultado.nome());
        assertEquals("maria@email.com", resultado.email());

        verify(repository).save(any(Usuario.class));
        verify(passwordEncoder).encode(dto.senha());
    }

    @Test
    void naoDeveCadastrarEmailDuplicado() {

        UsuarioRequestDTO dto = new UsuarioRequestDTO(
                "Maria Silva",
                "maria@email.com",
                "123.456.789-00",
                "86999999999",
                "Senha123!"
        );

        when(repository.existsByEmail(dto.email())).thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.cadastrar(dto)
        );

        verify(repository, never()).save(any(Usuario.class));
    }

    @Test
    void naoDeveCadastrarCpfDuplicado() {

        UsuarioRequestDTO dto = new UsuarioRequestDTO(
                "Maria Silva",
                "maria@email.com",
                "123.456.789-00",
                "86999999999",
                "Senha123!"
        );

        when(repository.existsByEmail(dto.email())).thenReturn(false);
        when(repository.existsByCpf(dto.cpf())).thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.cadastrar(dto)
        );

        verify(repository, never()).save(any(Usuario.class));
    }

    @Test
    void naoDevePermitirCidadaoNoCadastroInterno() {

        UsuarioInternoRequestDTO dto = new UsuarioInternoRequestDTO(
                "Maria Silva",
                "maria@email.com",
                "123.456.789-00",
                "86999999999",
                "Senha123!",
                PerfilUsuario.CIDADAO
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.cadastrarInterno(dto)
        );

        verify(repository, never()).save(any(Usuario.class));
    }

    @Test
    void deveCadastrarServidorComSucesso() {

        UsuarioInternoRequestDTO dto = new UsuarioInternoRequestDTO(
                "João Silva",
                "joao@email.com",
                "987.654.321-00",
                "86988888888",
                "Senha123!",
                PerfilUsuario.SERVIDOR
        );

        when(repository.existsByEmail(dto.email())).thenReturn(false);
        when(repository.existsByCpf(dto.cpf())).thenReturn(false);

        when(passwordEncoder.encode(dto.senha()))
                .thenReturn("senha-criptografada");

        when(repository.save(any(Usuario.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        var resultado = usuarioService.cadastrarInterno(dto);

        assertNotNull(resultado);
        assertEquals("João Silva", resultado.nome());

        verify(repository).save(any(Usuario.class));
    }

    @Test
void deveCadastrarPrimeiroGestorComChaveCorreta() {

    UsuarioInicialGestorRequestDTO dto =
            new UsuarioInicialGestorRequestDTO(
                    "Gestor Inicial",
                    "gestor@email.com",
                    "111.222.333-44",
                    "86999999999",
                    "Senha123!"
            );

    when(repository.existsByPerfil(PerfilUsuario.GESTOR))
            .thenReturn(false);

    when(repository.existsByEmail(dto.email())).thenReturn(false);
    when(repository.existsByCpf(dto.cpf())).thenReturn(false);

    when(passwordEncoder.encode(dto.senha()))
            .thenReturn("senha-criptografada");

    when(repository.save(any(Usuario.class)))
            .thenAnswer(invocacao -> invocacao.getArgument(0));

    var resultado = usuarioService.cadastrarPrimeiroGestor(
            dto,
            "CHAVE-TESTE-123"
    );

    assertNotNull(resultado);
    assertEquals("Gestor Inicial", resultado.nome());
    assertEquals("gestor@email.com", resultado.email());

    verify(repository).save(any(Usuario.class));
}

@Test
void naoDeveCadastrarPrimeiroGestorComChaveIncorreta() {

    UsuarioInicialGestorRequestDTO dto =
            new UsuarioInicialGestorRequestDTO(
                    "Gestor Inicial",
                    "gestor@email.com",
                    "111.222.333-44",
                    "86999999999",
                    "Senha123!"
            );

    when(repository.existsByPerfil(PerfilUsuario.GESTOR))
            .thenReturn(false);

    assertThrows(
            IllegalArgumentException.class,
            () -> usuarioService.cadastrarPrimeiroGestor(
                    dto,
                    "CHAVE-ERRADA"
            )
    );

    verify(repository, never()).save(any(Usuario.class));
}

@Test
void naoDeveCadastrarOutroGestorInicial() {

    UsuarioInicialGestorRequestDTO dto =
            new UsuarioInicialGestorRequestDTO(
                    "Outro Gestor",
                    "outro@email.com",
                    "555.666.777-88",
                    "86988888888",
                    "Senha123!"
            );

    when(repository.existsByPerfil(PerfilUsuario.GESTOR))
            .thenReturn(true);

    assertThrows(
            IllegalStateException.class,
            () -> usuarioService.cadastrarPrimeiroGestor(
                    dto,
                    "CHAVE-TESTE-123"
            )
    );

    verify(repository, never()).save(any(Usuario.class));
}


@Test
void deveRealizarLoginComEmailESenhaCorretos() {

    Usuario usuario = new Usuario(
            "Maria Silva",
            "maria@email.com",
            "123.456.789-00",
            "86999999999",
            "senha-criptografada"
    );

    ReflectionTestUtils.setField(usuario, "id", 1L);

    when(repository.findByEmail("maria@email.com"))
            .thenReturn(java.util.Optional.of(usuario));

    when(passwordEncoder.matches("Senha123!", "senha-criptografada"))
            .thenReturn(true);

    when(solicitacaoExclusaoRepository
            .existsByUsuarioIdAndStatus(1L, "APROVADA"))
            .thenReturn(false);

    when(jwtService.gerarToken(usuario))
            .thenReturn("token-teste");

    LoginRequestDTO dto = new LoginRequestDTO(
            "maria@email.com",
            "Senha123!"
    );

    var resultado = usuarioService.login(dto);

    assertNotNull(resultado);
    assertEquals("Maria Silva", resultado.nome());
    assertEquals("token-teste", resultado.token());
}

@Test
void deveRealizarLoginComCpfESenhaCorretos() {

    Usuario usuario = new Usuario(
            "Maria Silva",
            "maria@email.com",
            "123.456.789-00",
            "86999999999",
            "senha-criptografada"
    );

    ReflectionTestUtils.setField(usuario, "id", 1L);

    when(repository.findByEmail("123.456.789-00"))
            .thenReturn(java.util.Optional.empty());

    when(repository.findByCpf("123.456.789-00"))
            .thenReturn(java.util.Optional.of(usuario));

    when(passwordEncoder.matches("Senha123!", "senha-criptografada"))
            .thenReturn(true);

    when(solicitacaoExclusaoRepository
            .existsByUsuarioIdAndStatus(1L, "APROVADA"))
            .thenReturn(false);

    when(jwtService.gerarToken(usuario))
            .thenReturn("token-teste");

    LoginRequestDTO dto = new LoginRequestDTO(
            "123.456.789-00",
            "Senha123!"
    );

    var resultado = usuarioService.login(dto);

    assertNotNull(resultado);
    assertEquals("Maria Silva", resultado.nome());
}

@Test
void naoDeveRealizarLoginComSenhaIncorreta() {

    Usuario usuario = new Usuario(
            "Maria Silva",
            "maria@email.com",
            "123.456.789-00",
            "86999999999",
            "senha-criptografada"
    );

    when(repository.findByEmail("maria@email.com"))
            .thenReturn(java.util.Optional.of(usuario));

    when(passwordEncoder.matches("SenhaErrada!", "senha-criptografada"))
            .thenReturn(false);

    LoginRequestDTO dto = new LoginRequestDTO(
            "maria@email.com",
            "SenhaErrada!"
    );

    assertThrows(
            IllegalArgumentException.class,
            () -> usuarioService.login(dto)
    );

    verify(jwtService, never()).gerarToken(any(Usuario.class));
}

@Test
void naoDeveRealizarLoginComContaComExclusaoAprovada() {

    Usuario usuario = new Usuario(
            "Maria Silva",
            "maria@email.com",
            "123.456.789-00",
            "86999999999",
            "senha-criptografada"
    );

    ReflectionTestUtils.setField(usuario, "id", 1L);

    when(repository.findByEmail("maria@email.com"))
            .thenReturn(java.util.Optional.of(usuario));

    when(passwordEncoder.matches("Senha123!", "senha-criptografada"))
            .thenReturn(true);

    when(solicitacaoExclusaoRepository
            .existsByUsuarioIdAndStatus(1L, "APROVADA"))
            .thenReturn(true);

    LoginRequestDTO dto = new LoginRequestDTO(
            "maria@email.com",
            "Senha123!"
    );

    assertThrows(
            IllegalArgumentException.class,
            () -> usuarioService.login(dto)
    );

    verify(jwtService, never()).gerarToken(any(Usuario.class));
}

}
