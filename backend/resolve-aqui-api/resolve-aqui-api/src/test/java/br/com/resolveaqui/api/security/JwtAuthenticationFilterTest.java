
package br.com.resolveaqui.api.security;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import br.com.resolveaqui.api.model.Usuario;
import br.com.resolveaqui.api.model.PerfilUsuario;
import br.com.resolveaqui.api.repository.UsuarioRepository;
import br.com.resolveaqui.api.repository.SolicitacaoExclusaoRepository;
import br.com.resolveaqui.api.security.JwtService;
import br.com.resolveaqui.api.security.JwtAuthenticationFilter;

class JwtAuthenticationFilterTest {

    private JwtService jwtService;
    private UsuarioRepository usuarioRepository;
    private SolicitacaoExclusaoRepository solicitacaoRepository;
    private JwtAuthenticationFilter filtro;

    private Usuario usuario;
    private String token;

    @BeforeEach
    void configurar() {
        SecurityContextHolder.clearContext();

        jwtService = mock(JwtService.class);
        usuarioRepository = mock(UsuarioRepository.class);
        solicitacaoRepository = mock(SolicitacaoExclusaoRepository.class);

        filtro = new JwtAuthenticationFilter(
                jwtService,
                usuarioRepository,
                solicitacaoRepository
        );

        usuario = new Usuario(
                "Usuário Teste",
                "teste@resolveaqui.com",
                "12345678900",
                "86999999999",
                "senha-teste"
        );

        usuario.setPerfil(PerfilUsuario.CIDADAO);

        token = "token-valido";
    }

    @AfterEach
    void limparContexto() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void deveContinuarQuandoNaoHouverCabecalhoAuthorization() throws Exception {
        var request = new MockHttpServletRequest();
        var response = new MockHttpServletResponse();
        var chain = new MockFilterChain();

        filtro.doFilter(request, response, chain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        assertNotNull(chain.getRequest());
    }

    @Test
    void deveContinuarQuandoCabecalhoNaoForBearer() throws Exception {
        var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Basic abc123");

        var response = new MockHttpServletResponse();
        var chain = new MockFilterChain();

        filtro.doFilter(request, response, chain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        assertNotNull(chain.getRequest());
    }

    @Test
    void deveAutenticarUsuarioQuandoTokenForValido() throws Exception {
        var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);

        var response = new MockHttpServletResponse();
        var chain = new MockFilterChain();

        when(jwtService.validarToken(token)).thenReturn(true);
        when(jwtService.extrairEmail(token)).thenReturn(usuario.getEmail());
        when(usuarioRepository.findByEmail(usuario.getEmail()))
                .thenReturn(Optional.of(usuario));
        when(solicitacaoRepository.existsByUsuarioIdAndStatus(
                usuario.getId(), "APROVADA")).thenReturn(false);

        filtro.doFilter(request, response, chain);

        var autenticacao = SecurityContextHolder.getContext().getAuthentication();

        assertNotNull(autenticacao);
        assertEquals(usuario, autenticacao.getPrincipal());
        assertTrue(autenticacao.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_CIDADAO")));
    }

    @Test
    void naoDeveAutenticarQuandoTokenForInvalido() throws Exception {
        var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);

        var response = new MockHttpServletResponse();
        var chain = new MockFilterChain();

        when(jwtService.validarToken(token)).thenReturn(false);

        filtro.doFilter(request, response, chain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verifyNoInteractions(usuarioRepository);
    }

    @Test
    void naoDeveAutenticarQuandoUsuarioNaoForEncontrado() throws Exception {
        var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);

        var response = new MockHttpServletResponse();
        var chain = new MockFilterChain();

        when(jwtService.validarToken(token)).thenReturn(true);
        when(jwtService.extrairEmail(token)).thenReturn(usuario.getEmail());
        when(usuarioRepository.findByEmail(usuario.getEmail()))
                .thenReturn(Optional.empty());

        filtro.doFilter(request, response, chain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(solicitacaoRepository, never())
                .existsByUsuarioIdAndStatus(any(), anyString());
    }

    @Test
    void naoDeveAutenticarUsuarioComExclusaoAprovada() throws Exception {
        var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);

        var response = new MockHttpServletResponse();
        var chain = new MockFilterChain();

        when(jwtService.validarToken(token)).thenReturn(true);
        when(jwtService.extrairEmail(token)).thenReturn(usuario.getEmail());
        when(usuarioRepository.findByEmail(usuario.getEmail()))
                .thenReturn(Optional.of(usuario));
        when(solicitacaoRepository.existsByUsuarioIdAndStatus(
                usuario.getId(), "APROVADA")).thenReturn(true);

        filtro.doFilter(request, response, chain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void naoDeveSubstituirAutenticacaoExistente() throws Exception {
        var autenticacaoExistente =
                new UsernamePasswordAuthenticationToken(
                        "usuario",
                        null
                );

        SecurityContextHolder.getContext()
                .setAuthentication(autenticacaoExistente);

        var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);

        var response = new MockHttpServletResponse();
        var chain = new MockFilterChain();

        when(jwtService.validarToken(token)).thenReturn(true);

        filtro.doFilter(request, response, chain);

        assertSame(
                autenticacaoExistente,
                SecurityContextHolder.getContext().getAuthentication()
        );

        verifyNoInteractions(usuarioRepository);
    }

    @Test
    void deveLimparContextoQuandoOcorrerExcecao() throws Exception {
        var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);

        var response = new MockHttpServletResponse();
        var chain = new MockFilterChain();

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("anterior", null)
        );

        when(jwtService.validarToken(token))
                .thenThrow(new RuntimeException("Erro de validação"));

        filtro.doFilter(request, response, chain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        assertNotNull(chain.getRequest());
    }
}
