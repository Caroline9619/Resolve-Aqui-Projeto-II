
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
import br.com.resolveaqui.api.dto.AtualizarPerfilRequestDTO;
import br.com.resolveaqui.api.dto.AlterarSenhaRequestDTO;
import java.util.List;
import java.util.Optional;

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


@Test
void deveListarTodosOsUsuarios() {
    Usuario usuario = new Usuario(
            "Maria Silva",
            "maria@email.com",
            "12345678900",
            "86999999999",
            "senha"
    );

    when(repository.findAll()).thenReturn(List.of(usuario));

    var resultado = usuarioService.listarTodos();

    assertEquals(1, resultado.size());
    assertEquals("Maria Silva", resultado.get(0).nome());
    verify(repository).findAll();
}

@Test
void deveRetornarListaVaziaQuandoNaoExistiremUsuarios() {
    when(repository.findAll()).thenReturn(List.of());

    var resultado = usuarioService.listarTodos();

    assertTrue(resultado.isEmpty());
}

@Test
void naoDeveCadastrarGestorSemChaveConfigurada() {
    ReflectionTestUtils.setField(
            usuarioService,
            "chaveCadastroInicial",
            ""
    );

    UsuarioInicialGestorRequestDTO dto =
            new UsuarioInicialGestorRequestDTO(
                    "Gestor",
                    "gestor@email.com",
                    "11122233344",
                    "86999999999",
                    "Senha123!"
            );

    when(repository.existsByPerfil(PerfilUsuario.GESTOR))
            .thenReturn(false);

    assertThrows(
            IllegalStateException.class,
            () -> usuarioService.cadastrarPrimeiroGestor(dto, "CHAVE")
    );

    verify(repository, never()).save(any(Usuario.class));
}

@Test
void naoDeveCadastrarGestorComEmailDuplicado() {
    UsuarioInicialGestorRequestDTO dto =
            new UsuarioInicialGestorRequestDTO(
                    "Gestor",
                    "gestor@email.com",
                    "11122233344",
                    "86999999999",
                    "Senha123!"
            );

    when(repository.existsByPerfil(PerfilUsuario.GESTOR))
            .thenReturn(false);
    when(repository.existsByEmail(dto.email())).thenReturn(true);

    assertThrows(
            IllegalArgumentException.class,
            () -> usuarioService.cadastrarPrimeiroGestor(
                    dto, "CHAVE-TESTE-123"
            )
    );

    verify(repository, never()).save(any(Usuario.class));
}

@Test
void naoDeveCadastrarGestorComCpfDuplicado() {
    UsuarioInicialGestorRequestDTO dto =
            new UsuarioInicialGestorRequestDTO(
                    "Gestor",
                    "gestor@email.com",
                    "11122233344",
                    "86999999999",
                    "Senha123!"
            );

    when(repository.existsByPerfil(PerfilUsuario.GESTOR))
            .thenReturn(false);
    when(repository.existsByEmail(dto.email())).thenReturn(false);
    when(repository.existsByCpf(dto.cpf())).thenReturn(true);

    assertThrows(
            IllegalArgumentException.class,
            () -> usuarioService.cadastrarPrimeiroGestor(
                    dto, "CHAVE-TESTE-123"
            )
    );

    verify(repository, never()).save(any(Usuario.class));
}

@Test
void deveBuscarMeuPerfil() {
    Usuario usuario = new Usuario(
            "Maria Silva",
            "maria@email.com",
            "12345678900",
            "86999999999",
            "senha"
    );

    ReflectionTestUtils.setField(usuario, "id", 1L);

    when(repository.findById(1L)).thenReturn(Optional.of(usuario));

    var resultado = usuarioService.buscarMeuPerfil(usuario);

    assertEquals("Maria Silva", resultado.nome());
    assertEquals("maria@email.com", resultado.email());
}

@Test
void naoDeveBuscarPerfilDeUsuarioNaoAutenticado() {
    assertThrows(
            IllegalArgumentException.class,
            () -> usuarioService.buscarMeuPerfil(null)
    );
}

@Test
void naoDeveBuscarPerfilQuandoUsuarioNaoPossuiId() {
    Usuario usuario = new Usuario();

    assertThrows(
            IllegalArgumentException.class,
            () -> usuarioService.buscarMeuPerfil(usuario)
    );
}

@Test
void naoDeveBuscarPerfilQuandoUsuarioNaoExiste() {
    Usuario usuario = new Usuario();
    ReflectionTestUtils.setField(usuario, "id", 99L);

    when(repository.findById(99L)).thenReturn(Optional.empty());

    assertThrows(
            IllegalArgumentException.class,
            () -> usuarioService.buscarMeuPerfil(usuario)
    );
}

@Test
void deveAtualizarMeuPerfil() {
    Usuario usuario = new Usuario(
            "Maria Silva",
            "maria@email.com",
            "12345678900",
            "86999999999",
            "senha"
    );

    ReflectionTestUtils.setField(usuario, "id", 1L);

    AtualizarPerfilRequestDTO dto = new AtualizarPerfilRequestDTO(
            "Maria Souza",
            "maria.nova@email.com",
            "86988888888"
    );

    when(repository.findById(1L)).thenReturn(Optional.of(usuario));
    when(repository.existsByEmailAndIdNot("maria.nova@email.com", 1L))
            .thenReturn(false);
    when(repository.save(any(Usuario.class)))
            .thenAnswer(invocacao -> invocacao.getArgument(0));
    when(jwtService.gerarToken(any(Usuario.class)))
            .thenReturn("novo-token");

    var resultado = usuarioService.atualizarMeuPerfil(usuario, dto);

    assertEquals("Maria Souza", resultado.nome());
    assertEquals("maria.nova@email.com", resultado.email());
    assertEquals("novo-token", resultado.token());

    verify(repository).save(usuario);
}

@Test
void naoDeveAtualizarPerfilComEmailDuplicado() {
    Usuario usuario = new Usuario(
            "Maria Silva",
            "maria@email.com",
            "12345678900",
            "86999999999",
            "senha"
    );

    ReflectionTestUtils.setField(usuario, "id", 1L);

    AtualizarPerfilRequestDTO dto = new AtualizarPerfilRequestDTO(
            "Maria Souza",
            "outro@email.com",
            "86988888888"
    );

    when(repository.findById(1L)).thenReturn(Optional.of(usuario));
    when(repository.existsByEmailAndIdNot("outro@email.com", 1L))
            .thenReturn(true);

    assertThrows(
            IllegalArgumentException.class,
            () -> usuarioService.atualizarMeuPerfil(usuario, dto)
    );

    verify(repository, never()).save(any(Usuario.class));
}

@Test
void deveAlterarMinhaSenha() {
    Usuario usuario = new Usuario(
            "Maria Silva",
            "maria@email.com",
            "12345678900",
            "86999999999",
            "senha-antiga"
    );

    ReflectionTestUtils.setField(usuario, "id", 1L);

    AlterarSenhaRequestDTO dto = new AlterarSenhaRequestDTO(
            "SenhaAntiga123!",
            "SenhaNova123!"
    );

    when(repository.findById(1L)).thenReturn(Optional.of(usuario));
    when(passwordEncoder.matches("SenhaAntiga123!", "senha-antiga"))
            .thenReturn(true);
    when(passwordEncoder.encode("SenhaNova123!"))
            .thenReturn("senha-nova-criptografada");

    usuarioService.alterarMinhaSenha(usuario, dto);

    assertEquals("senha-nova-criptografada", usuario.getSenha());
    verify(repository).save(usuario);
}

@Test
void naoDeveAlterarSenhaComSenhaAtualIncorreta() {
    Usuario usuario = new Usuario(
            "Maria Silva",
            "maria@email.com",
            "12345678900",
            "86999999999",
            "senha-antiga"
    );

    ReflectionTestUtils.setField(usuario, "id", 1L);

    AlterarSenhaRequestDTO dto = new AlterarSenhaRequestDTO(
            "SenhaErrada123!",
            "SenhaNova123!"
    );

    when(repository.findById(1L)).thenReturn(Optional.of(usuario));
    when(passwordEncoder.matches("SenhaErrada123!", "senha-antiga"))
            .thenReturn(false);

    assertThrows(
            IllegalArgumentException.class,
            () -> usuarioService.alterarMinhaSenha(usuario, dto)
    );

    verify(repository, never()).save(any(Usuario.class));
}

@Test
void naoDeveAlterarSenhaComNovaSenhaMenorQueOitoCaracteres() {
    Usuario usuario = new Usuario(
            "Maria Silva",
            "maria@email.com",
            "12345678900",
            "86999999999",
            "senha-antiga"
    );

    ReflectionTestUtils.setField(usuario, "id", 1L);

    AlterarSenhaRequestDTO dto = new AlterarSenhaRequestDTO(
            "SenhaAntiga123!",
            "1234567"
    );

    when(repository.findById(1L)).thenReturn(Optional.of(usuario));
    when(passwordEncoder.matches("SenhaAntiga123!", "senha-antiga"))
            .thenReturn(true);

    assertThrows(
            IllegalArgumentException.class,
            () -> usuarioService.alterarMinhaSenha(usuario, dto)
    );

    verify(repository, never()).save(any(Usuario.class));
}


@Test
void naoDeveCadastrarServidorComEmailDuplicado() {
    UsuarioInternoRequestDTO dto = new UsuarioInternoRequestDTO(
            "João Silva",
            "joao@email.com",
            "98765432100",
            "86988888888",
            "Senha123!",
            PerfilUsuario.SERVIDOR
    );

    when(repository.existsByEmail(dto.email())).thenReturn(true);

    assertThrows(
            IllegalArgumentException.class,
            () -> usuarioService.cadastrarInterno(dto)
    );

    verify(repository, never()).save(any(Usuario.class));
}

@Test
void naoDeveCadastrarServidorComCpfDuplicado() {
    UsuarioInternoRequestDTO dto = new UsuarioInternoRequestDTO(
            "João Silva",
            "joao@email.com",
            "98765432100",
            "86988888888",
            "Senha123!",
            PerfilUsuario.SERVIDOR
    );

    when(repository.existsByEmail(dto.email())).thenReturn(false);
    when(repository.existsByCpf(dto.cpf())).thenReturn(true);

    assertThrows(
            IllegalArgumentException.class,
            () -> usuarioService.cadastrarInterno(dto)
    );

    verify(repository, never()).save(any(Usuario.class));
}

@Test
void naoDeveCadastrarGestorComChaveNula() {
    UsuarioInicialGestorRequestDTO dto =
            new UsuarioInicialGestorRequestDTO(
                    "Gestor",
                    "gestor@email.com",
                    "11122233344",
                    "86999999999",
                    "Senha123!"
            );

    when(repository.existsByPerfil(PerfilUsuario.GESTOR))
            .thenReturn(false);

    assertThrows(
            IllegalArgumentException.class,
            () -> usuarioService.cadastrarPrimeiroGestor(dto, null)
    );

    verify(repository, never()).save(any(Usuario.class));
}

@Test
void naoDeveRealizarLoginQuandoUsuarioNaoExiste() {
    LoginRequestDTO dto = new LoginRequestDTO(
            "inexistente@email.com",
            "Senha123!"
    );

    when(repository.findByEmail("inexistente@email.com"))
            .thenReturn(Optional.empty());

    when(repository.findByCpf("inexistente@email.com"))
            .thenReturn(Optional.empty());

    assertThrows(
            IllegalArgumentException.class,
            () -> usuarioService.login(dto)
    );

    verify(jwtService, never()).gerarToken(any(Usuario.class));
}

@Test
void naoDeveAtualizarPerfilComNomeNulo() {
    Usuario usuario = new Usuario(
            "Maria Silva",
            "maria@email.com",
            "12345678900",
            "86999999999",
            "senha"
    );

    ReflectionTestUtils.setField(usuario, "id", 1L);

    AtualizarPerfilRequestDTO dto = new AtualizarPerfilRequestDTO(
            null,
            "maria.nova@email.com",
            "86988888888"
    );

    when(repository.findById(1L)).thenReturn(Optional.of(usuario));

    assertThrows(
            IllegalArgumentException.class,
            () -> usuarioService.atualizarMeuPerfil(usuario, dto)
    );

    verify(repository, never()).save(any(Usuario.class));
}

@Test
void naoDeveAtualizarPerfilComEmailEmBranco() {
    Usuario usuario = new Usuario(
            "Maria Silva",
            "maria@email.com",
            "12345678900",
            "86999999999",
            "senha"
    );

    ReflectionTestUtils.setField(usuario, "id", 1L);

    AtualizarPerfilRequestDTO dto = new AtualizarPerfilRequestDTO(
            "Maria Silva",
            "   ",
            "86988888888"
    );

    when(repository.findById(1L)).thenReturn(Optional.of(usuario));

    assertThrows(
            IllegalArgumentException.class,
            () -> usuarioService.atualizarMeuPerfil(usuario, dto)
    );

    verify(repository, never()).save(any(Usuario.class));
}

@Test
void naoDeveAtualizarPerfilComCelularNulo() {
    Usuario usuario = new Usuario(
            "Maria Silva",
            "maria@email.com",
            "12345678900",
            "86999999999",
            "senha"
    );

    ReflectionTestUtils.setField(usuario, "id", 1L);

    AtualizarPerfilRequestDTO dto = new AtualizarPerfilRequestDTO(
            "Maria Silva",
            "maria.nova@email.com",
            null
    );

    when(repository.findById(1L)).thenReturn(Optional.of(usuario));

    assertThrows(
            IllegalArgumentException.class,
            () -> usuarioService.atualizarMeuPerfil(usuario, dto)
    );

    verify(repository, never()).save(any(Usuario.class));
}

@Test
void naoDeveAlterarSenhaComSenhaAtualEmBranco() {
    Usuario usuario = new Usuario(
            "Maria Silva",
            "maria@email.com",
            "12345678900",
            "86999999999",
            "senha-antiga"
    );

    ReflectionTestUtils.setField(usuario, "id", 1L);

    AlterarSenhaRequestDTO dto = new AlterarSenhaRequestDTO(
            "   ",
            "SenhaNova123!"
    );

    when(repository.findById(1L)).thenReturn(Optional.of(usuario));

    assertThrows(
            IllegalArgumentException.class,
            () -> usuarioService.alterarMinhaSenha(usuario, dto)
    );

    verify(repository, never()).save(any(Usuario.class));
}

@Test
void naoDeveAlterarSenhaComNovaSenhaNula() {
    Usuario usuario = new Usuario(
            "Maria Silva",
            "maria@email.com",
            "12345678900",
            "86999999999",
            "senha-antiga"
    );

    ReflectionTestUtils.setField(usuario, "id", 1L);

    AlterarSenhaRequestDTO dto = new AlterarSenhaRequestDTO(
            "SenhaAntiga123!",
            null
    );

    when(repository.findById(1L)).thenReturn(Optional.of(usuario));

    assertThrows(
            IllegalArgumentException.class,
            () -> usuarioService.alterarMinhaSenha(usuario, dto)
    );

    verify(repository, never()).save(any(Usuario.class));
}

@Test
void naoDeveAtualizarPerfilComNomeEmBranco() {

    Usuario usuarioTeste = new Usuario(
            "Usuário Teste",
            "teste@resolveaqui.com",
            "12345678900",
            "86999999999",
            "senha-criptografada"
    );

    ReflectionTestUtils.setField(usuarioTeste, "id", 1L);

when(repository.findById(1L))
        .thenReturn(Optional.of(usuarioTeste));

    AtualizarPerfilRequestDTO dto =
            new AtualizarPerfilRequestDTO(
                    "   ",
                    "novo@resolveaqui.com",
                    "86999999999"
            );

    IllegalArgumentException excecao = assertThrows(
            IllegalArgumentException.class,
            () -> usuarioService.atualizarMeuPerfil(usuarioTeste, dto)
    );

    assertEquals(
            "Preencha todos os campos obrigatórios.",
            excecao.getMessage()
    );
}

@Test
void naoDeveAtualizarPerfilComEmailNulo() {

    Usuario usuario = new Usuario(
            "Maria Silva",
            "maria@email.com",
            "12345678900",
            "86999999999",
            "senha"
    );

    ReflectionTestUtils.setField(usuario, "id", 1L);

    AtualizarPerfilRequestDTO dto = new AtualizarPerfilRequestDTO(
            "Maria Silva",
            null,
            "86988888888"
    );

    when(repository.findById(1L))
            .thenReturn(Optional.of(usuario));

    assertThrows(
            IllegalArgumentException.class,
            () -> usuarioService.atualizarMeuPerfil(usuario, dto)
    );

    verify(repository, never()).save(any(Usuario.class));
}

@Test
void naoDeveAtualizarPerfilComCelularEmBranco() {

    Usuario usuario = new Usuario(
            "Maria Silva",
            "maria@email.com",
            "12345678900",
            "86999999999",
            "senha"
    );

    ReflectionTestUtils.setField(usuario, "id", 1L);

    AtualizarPerfilRequestDTO dto = new AtualizarPerfilRequestDTO(
            "Maria Silva",
            "maria@email.com",
            "   "
    );

    when(repository.findById(1L))
            .thenReturn(Optional.of(usuario));

    assertThrows(
            IllegalArgumentException.class,
            () -> usuarioService.atualizarMeuPerfil(usuario, dto)
    );

    verify(repository, never()).save(any(Usuario.class));
}

@Test
void naoDeveCadastrarGestorQuandoChaveConfiguradaEhNula() {

    ReflectionTestUtils.setField(
            usuarioService,
            "chaveCadastroInicial",
            null
    );

    UsuarioInicialGestorRequestDTO dto =
            new UsuarioInicialGestorRequestDTO(
                    "Gestor",
                    "gestor@email.com",
                    "11122233344",
                    "86999999999",
                    "Senha123!"
            );

    when(repository.existsByPerfil(PerfilUsuario.GESTOR))
            .thenReturn(false);

    assertThrows(
            IllegalStateException.class,
            () -> usuarioService.cadastrarPrimeiroGestor(dto, "CHAVE")
    );

    verify(repository, never()).save(any(Usuario.class));
}

@Test
void naoDeveAlterarSenhaQuandoSenhaAtualEhNula() {

    Usuario usuario = new Usuario();
    ReflectionTestUtils.setField(usuario, "id", 1L);
    usuario.setSenha("senha-criptografada");

    when(repository.findById(1L))
            .thenReturn(Optional.of(usuario));

    AlterarSenhaRequestDTO dto =
            new AlterarSenhaRequestDTO(null, "NovaSenha123!");

    assertThrows(
            IllegalArgumentException.class,
            () -> usuarioService.alterarMinhaSenha(usuario, dto)
    );

    verify(repository, never()).save(any(Usuario.class));
}

@Test
void naoDeveAlterarSenhaQuandoNovaSenhaEstaEmBranco() {

    Usuario usuario = new Usuario();
    ReflectionTestUtils.setField(usuario, "id", 1L);
    usuario.setSenha("senha-criptografada");

    when(repository.findById(1L))
            .thenReturn(Optional.of(usuario));

    AlterarSenhaRequestDTO dto =
            new AlterarSenhaRequestDTO("SenhaAtual123!", "   ");

    assertThrows(
            IllegalArgumentException.class,
            () -> usuarioService.alterarMinhaSenha(usuario, dto)
    );

    verify(repository, never()).save(any(Usuario.class));
}

@Test
void naoDeveAlterarSenhaQuandoNovaSenhaEhNulaComSenhaAtualValida() {

    Usuario usuario = new Usuario();
    ReflectionTestUtils.setField(usuario, "id", 1L);
    usuario.setSenha("senha-criptografada");

    when(repository.findById(1L))
            .thenReturn(Optional.of(usuario));

    AlterarSenhaRequestDTO dto =
            new AlterarSenhaRequestDTO("SenhaAtual123!", null);

    assertThrows(
            IllegalArgumentException.class,
            () -> usuarioService.alterarMinhaSenha(usuario, dto)
    );

    verify(repository, never()).save(any(Usuario.class));
}

}
