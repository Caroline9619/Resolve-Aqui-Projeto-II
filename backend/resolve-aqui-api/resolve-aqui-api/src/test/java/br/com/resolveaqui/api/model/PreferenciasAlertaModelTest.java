
package br.com.resolveaqui.api.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class PreferenciasAlertaModelTest {

    @Test
    void deveCriarPreferenciasComConstrutorVazio() {
        PreferenciasAlerta preferencias = new PreferenciasAlerta();

        assertNull(preferencias.getId());
        assertNull(preferencias.getUsuario());

        assertTrue(preferencias.isAlertaRegistrada());
        assertTrue(preferencias.isAlertaAnalise());
        assertTrue(preferencias.isAlertaEncaminhada());
        assertTrue(preferencias.isAlertaAtendimento());
        assertTrue(preferencias.isAlertaConcluida());
        assertTrue(preferencias.isAlertaVencimento());
        assertTrue(preferencias.isAlertaAtraso());
    }

    @Test
    void deveCriarPreferenciasAssociadasAoUsuario() {
        Usuario usuario = new Usuario();

        PreferenciasAlerta preferencias = new PreferenciasAlerta(usuario);

        assertEquals(usuario, preferencias.getUsuario());
    }

    @Test
    void deveAlterarUsuario() {
        PreferenciasAlerta preferencias = new PreferenciasAlerta();
        Usuario usuario = new Usuario();

        preferencias.setUsuario(usuario);

        assertEquals(usuario, preferencias.getUsuario());
    }

    @Test
    void deveDesativarTodosOsAlertas() {
        PreferenciasAlerta preferencias = new PreferenciasAlerta();

        preferencias.setAlertaRegistrada(false);
        preferencias.setAlertaAnalise(false);
        preferencias.setAlertaEncaminhada(false);
        preferencias.setAlertaAtendimento(false);
        preferencias.setAlertaConcluida(false);
        preferencias.setAlertaVencimento(false);
        preferencias.setAlertaAtraso(false);

        assertFalse(preferencias.isAlertaRegistrada());
        assertFalse(preferencias.isAlertaAnalise());
        assertFalse(preferencias.isAlertaEncaminhada());
        assertFalse(preferencias.isAlertaAtendimento());
        assertFalse(preferencias.isAlertaConcluida());
        assertFalse(preferencias.isAlertaVencimento());
        assertFalse(preferencias.isAlertaAtraso());
    }

    @Test
    void deveReativarAlertasIndividualmente() {
        PreferenciasAlerta preferencias = new PreferenciasAlerta();

        preferencias.setAlertaRegistrada(false);
        preferencias.setAlertaAnalise(false);
        preferencias.setAlertaEncaminhada(false);
        preferencias.setAlertaAtendimento(false);
        preferencias.setAlertaConcluida(false);
        preferencias.setAlertaVencimento(false);
        preferencias.setAlertaAtraso(false);

        preferencias.setAlertaRegistrada(true);
        preferencias.setAlertaAnalise(true);
        preferencias.setAlertaEncaminhada(true);
        preferencias.setAlertaAtendimento(true);
        preferencias.setAlertaConcluida(true);
        preferencias.setAlertaVencimento(true);
        preferencias.setAlertaAtraso(true);

        assertTrue(preferencias.isAlertaRegistrada());
        assertTrue(preferencias.isAlertaAnalise());
        assertTrue(preferencias.isAlertaEncaminhada());
        assertTrue(preferencias.isAlertaAtendimento());
        assertTrue(preferencias.isAlertaConcluida());
        assertTrue(preferencias.isAlertaVencimento());
        assertTrue(preferencias.isAlertaAtraso());
    }
}
