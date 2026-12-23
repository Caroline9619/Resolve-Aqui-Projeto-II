
package br.com.resolveaqui.api.security;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Base64;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.com.resolveaqui.api.model.Usuario;
import br.com.resolveaqui.api.model.PerfilUsuario;
import br.com.resolveaqui.api.security.JwtService;

class JwtServiceTest {

    private JwtService jwtService;
    private Usuario usuario;

    @BeforeEach
    void configurar() {
        String segredo = Base64.getEncoder().encodeToString(
                "minha-chave-secreta-para-testes-resolve-aqui-2026"
                        .getBytes()
        );

        jwtService = new JwtService(segredo, 3600000);

        usuario = new Usuario(
                "Usuário Teste",
                "teste@resolveaqui.com",
                "12345678900",
                "86999999999",
                "senha-teste"
        );

        usuario.setPerfil(PerfilUsuario.CIDADAO);
    }

    @Test
    void deveGerarTokenValido() {
        String token = jwtService.gerarToken(usuario);

        assertNotNull(token);
        assertFalse(token.isBlank());
        assertTrue(jwtService.validarToken(token));
    }

    @Test
    void deveExtrairEmailDoToken() {
        String token = jwtService.gerarToken(usuario);

        String email = jwtService.extrairEmail(token);

        assertEquals("teste@resolveaqui.com", email);
    }

    @Test
    void deveRetornarFalsoQuandoTokenForInvalido() {
        assertFalse(jwtService.validarToken("token.invalido.teste"));
    }

    @Test
    void deveRetornarFalsoQuandoTokenEstiverVazio() {
        assertFalse(jwtService.validarToken(""));
    }

    @Test
    void deveRetornarFalsoQuandoTokenForDeOutraChave() {
        String token = jwtService.gerarToken(usuario);

        String outraChave = Base64.getEncoder().encodeToString(
                "outra-chave-secreta-para-testes-resolve-aqui-2026"
                        .getBytes()
        );

        JwtService outroJwtService = new JwtService(outraChave, 3600000);

        assertFalse(outroJwtService.validarToken(token));
    }

    @Test
    void deveFalharAoExtrairEmailDeTokenInvalido() {
        assertThrows(
                Exception.class,
                () -> jwtService.extrairEmail("token.invalido")
        );
    }
}
