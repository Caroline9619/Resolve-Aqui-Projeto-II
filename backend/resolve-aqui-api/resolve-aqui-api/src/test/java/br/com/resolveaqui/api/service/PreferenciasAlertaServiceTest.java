package br.com.resolveaqui.api.service;

import br.com.resolveaqui.api.dto.PreferenciasAlertaDTO;
import br.com.resolveaqui.api.model.PreferenciasAlerta;
import br.com.resolveaqui.api.model.Usuario;
import br.com.resolveaqui.api.repository.PreferenciasAlertaRepository;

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
class PreferenciasAlertaServiceTest {

    @Mock
    private PreferenciasAlertaRepository repository;

    @InjectMocks
    private PreferenciasAlertaService service;

    @Test
    void deveBuscarPreferenciasExistentes() {

        Usuario usuario = new Usuario();
        ReflectionTestUtils.setField(usuario, "id", 1L);

        PreferenciasAlerta preferencias = new PreferenciasAlerta(usuario);

        when(repository.findByUsuarioId(1L))
                .thenReturn(Optional.of(preferencias));

        PreferenciasAlertaDTO resultado = service.buscarOuCriar(usuario);

        assertNotNull(resultado);

        verify(repository).findByUsuarioId(1L);
        verify(repository, never()).save(any(PreferenciasAlerta.class));
    }

    @Test
void deveCriarPreferenciasQuandoNaoExistirem() {

    Usuario usuario = new Usuario();
    ReflectionTestUtils.setField(usuario, "id", 2L);

    when(repository.findByUsuarioId(2L))
            .thenReturn(Optional.empty());

    when(repository.save(any(PreferenciasAlerta.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

    PreferenciasAlertaDTO resultado = service.buscarOuCriar(usuario);

    assertNotNull(resultado);

    verify(repository).findByUsuarioId(2L);
    verify(repository).save(any(PreferenciasAlerta.class));
}

@Test
void deveSalvarPreferenciasDeAlertas() {

    Usuario usuario = new Usuario();
    ReflectionTestUtils.setField(usuario, "id", 3L);

    PreferenciasAlerta preferencias = new PreferenciasAlerta(usuario);

    PreferenciasAlertaDTO dto = new PreferenciasAlertaDTO();

    dto.setAlertaRegistrada(true);
    dto.setAlertaAnalise(false);
    dto.setAlertaEncaminhada(true);
    dto.setAlertaAtendimento(false);
    dto.setAlertaConcluida(true);
    dto.setAlertaVencimento(false);
    dto.setAlertaAtraso(true);

    when(repository.findByUsuarioId(3L))
            .thenReturn(Optional.of(preferencias));

    when(repository.save(any(PreferenciasAlerta.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

    PreferenciasAlertaDTO resultado = service.salvar(usuario, dto);

    assertNotNull(resultado);

    assertTrue(resultado.isAlertaRegistrada());
    assertFalse(resultado.isAlertaAnalise());
    assertTrue(resultado.isAlertaEncaminhada());
    assertFalse(resultado.isAlertaAtendimento());
    assertTrue(resultado.isAlertaConcluida());
    assertFalse(resultado.isAlertaVencimento());
    assertTrue(resultado.isAlertaAtraso());

    verify(repository).findByUsuarioId(3L);
    verify(repository).save(preferencias);
}

@Test
void deveCriarPreferenciasAoSalvarPelaPrimeiraVez() {

    Usuario usuario = new Usuario();
    ReflectionTestUtils.setField(usuario, "id", 4L);

    PreferenciasAlertaDTO dto = new PreferenciasAlertaDTO();

    dto.setAlertaRegistrada(true);
    dto.setAlertaAnalise(true);
    dto.setAlertaEncaminhada(false);
    dto.setAlertaAtendimento(true);
    dto.setAlertaConcluida(false);
    dto.setAlertaVencimento(true);
    dto.setAlertaAtraso(false);

    when(repository.findByUsuarioId(4L))
            .thenReturn(Optional.empty());

    when(repository.save(any(PreferenciasAlerta.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

    PreferenciasAlertaDTO resultado = service.salvar(usuario, dto);

    assertNotNull(resultado);
    assertTrue(resultado.isAlertaRegistrada());
    assertTrue(resultado.isAlertaAnalise());
    assertFalse(resultado.isAlertaEncaminhada());
    assertTrue(resultado.isAlertaAtendimento());
    assertFalse(resultado.isAlertaConcluida());
    assertTrue(resultado.isAlertaVencimento());
    assertFalse(resultado.isAlertaAtraso());

    verify(repository).findByUsuarioId(4L);
    verify(repository).save(any(PreferenciasAlerta.class));
}

}