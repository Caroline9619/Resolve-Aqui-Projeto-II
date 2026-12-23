
package br.com.resolveaqui.api.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class UsuarioModelTest {

    @Test
    void deveCriarUsuarioPeloConstrutor() {
        Usuario usuario = new Usuario(
                "Maria Silva",
                "maria@email.com",
                "12345678900",
                "86999999999",
                "senha123"
        );

        assertEquals("Maria Silva", usuario.getNome());
        assertEquals("maria@email.com", usuario.getEmail());
        assertEquals("12345678900", usuario.getCpf());
        assertEquals("86999999999", usuario.getCelular());
        assertEquals("senha123", usuario.getSenha());
        assertEquals(PerfilUsuario.CIDADAO, usuario.getPerfil());
        assertNull(usuario.getId());
    }

    @Test
    void deveCriarUsuarioPeloConstrutorVazio() {
        Usuario usuario = new Usuario();

        assertNull(usuario.getId());
        assertNull(usuario.getNome());
        assertNull(usuario.getEmail());
        assertNull(usuario.getCpf());
        assertNull(usuario.getCelular());
        assertNull(usuario.getSenha());
        assertEquals(PerfilUsuario.CIDADAO, usuario.getPerfil());
    }

    @Test
    void deveAlterarNome() {
        Usuario usuario = new Usuario();

        usuario.setNome("João Silva");

        assertEquals("João Silva", usuario.getNome());
    }

    @Test
    void deveAlterarEmail() {
        Usuario usuario = new Usuario();

        usuario.setEmail("joao@email.com");

        assertEquals("joao@email.com", usuario.getEmail());
    }

    @Test
    void deveAlterarCpf() {
        Usuario usuario = new Usuario();

        usuario.setCpf("98765432100");

        assertEquals("98765432100", usuario.getCpf());
    }

    @Test
    void deveAlterarCelular() {
        Usuario usuario = new Usuario();

        usuario.setCelular("86988888888");

        assertEquals("86988888888", usuario.getCelular());
    }

    @Test
    void deveAlterarSenha() {
        Usuario usuario = new Usuario();

        usuario.setSenha("novaSenha123");

        assertEquals("novaSenha123", usuario.getSenha());
    }

    @Test
    void deveAlterarPerfil() {
        Usuario usuario = new Usuario();

        usuario.setPerfil(PerfilUsuario.GESTOR);

        assertEquals(PerfilUsuario.GESTOR, usuario.getPerfil());
    }

    @Test
    void devePermitirAlterarPerfilParaServidor() {
        Usuario usuario = new Usuario();

        usuario.setPerfil(PerfilUsuario.SERVIDOR);

        assertEquals(PerfilUsuario.SERVIDOR, usuario.getPerfil());
    }
}
