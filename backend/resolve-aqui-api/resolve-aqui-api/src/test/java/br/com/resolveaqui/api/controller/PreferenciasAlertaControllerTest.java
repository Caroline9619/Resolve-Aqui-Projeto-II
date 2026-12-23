
package br.com.resolveaqui.api.controller;

import br.com.resolveaqui.api.dto.PreferenciasAlertaDTO;
import br.com.resolveaqui.api.model.Usuario;
import br.com.resolveaqui.api.repository.SolicitacaoExclusaoRepository;
import br.com.resolveaqui.api.repository.UsuarioRepository;
import br.com.resolveaqui.api.security.JwtService;
import br.com.resolveaqui.api.security.SecurityConfig;
import br.com.resolveaqui.api.service.PreferenciasAlertaService;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PreferenciasAlertaController.class)
@Import(SecurityConfig.class)
class PreferenciasAlertaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PreferenciasAlertaService preferenciasService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UsuarioRepository usuarioRepository;

    @MockitoBean
    private SolicitacaoExclusaoRepository solicitacaoExclusaoRepository;

    private Usuario criarUsuario() {
        return new Usuario(
                "Maria Silva",
                "maria@email.com",
                "12345678901",
                "86999999999",
                "senha123"
        );
    }

    private RequestPostProcessor usuarioAutenticado() {
        Usuario usuario = criarUsuario();

        var autenticacao = new UsernamePasswordAuthenticationToken(
                usuario,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_CIDADAO"))
        );

        return authentication(autenticacao);
    }

    private PreferenciasAlertaDTO criarPreferencias() {
        PreferenciasAlertaDTO dto = new PreferenciasAlertaDTO();

        dto.setAlertaRegistrada(true);
        dto.setAlertaAnalise(true);
        dto.setAlertaEncaminhada(false);
        dto.setAlertaAtendimento(true);
        dto.setAlertaConcluida(false);
        dto.setAlertaVencimento(true);
        dto.setAlertaAtraso(true);

        return dto;
    }

    @Test
    void deveBuscarPreferenciasDoUsuario() throws Exception {
        when(preferenciasService.buscarOuCriar(any(Usuario.class)))
                .thenReturn(criarPreferencias());

        mockMvc.perform(get("/api/preferencias-alertas")
                        .with(usuarioAutenticado()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alertaRegistrada").value(true))
                .andExpect(jsonPath("$.alertaAnalise").value(true))
                .andExpect(jsonPath("$.alertaEncaminhada").value(false))
                .andExpect(jsonPath("$.alertaAtendimento").value(true))
                .andExpect(jsonPath("$.alertaConcluida").value(false))
                .andExpect(jsonPath("$.alertaVencimento").value(true))
                .andExpect(jsonPath("$.alertaAtraso").value(true));
    }

    @Test
    void deveSalvarPreferenciasDoUsuario() throws Exception {
        when(preferenciasService.salvar(
                any(Usuario.class),
                any(PreferenciasAlertaDTO.class)))
                .thenReturn(criarPreferencias());

        String json = """
                {
                    "alertaRegistrada": true,
                    "alertaAnalise": true,
                    "alertaEncaminhada": false,
                    "alertaAtendimento": true,
                    "alertaConcluida": false,
                    "alertaVencimento": true,
                    "alertaAtraso": true
                }
                """;

        mockMvc.perform(put("/api/preferencias-alertas")
                        .with(usuarioAutenticado())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alertaRegistrada").value(true))
                .andExpect(jsonPath("$.alertaEncaminhada").value(false))
                .andExpect(jsonPath("$.alertaAtraso").value(true));
    }

    @Test
    void deveEnviarUsuarioAoServicoAoBuscarPreferencias() throws Exception {
        when(preferenciasService.buscarOuCriar(any(Usuario.class)))
                .thenReturn(criarPreferencias());

        mockMvc.perform(get("/api/preferencias-alertas")
                        .with(usuarioAutenticado()))
                .andExpect(status().isOk());

        verify(preferenciasService)
                .buscarOuCriar(any(Usuario.class));
    }

    @Test
    void deveEnviarDadosAoServicoAoSalvarPreferencias() throws Exception {
        when(preferenciasService.salvar(
                any(Usuario.class),
                any(PreferenciasAlertaDTO.class)))
                .thenReturn(criarPreferencias());

        String json = """
                {
                    "alertaRegistrada": false,
                    "alertaAnalise": false,
                    "alertaEncaminhada": true,
                    "alertaAtendimento": false,
                    "alertaConcluida": true,
                    "alertaVencimento": false,
                    "alertaAtraso": false
                }
                """;

        mockMvc.perform(put("/api/preferencias-alertas")
                        .with(usuarioAutenticado())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());

        verify(preferenciasService)
                .salvar(
                        any(Usuario.class),
                        any(PreferenciasAlertaDTO.class));
    }
}
