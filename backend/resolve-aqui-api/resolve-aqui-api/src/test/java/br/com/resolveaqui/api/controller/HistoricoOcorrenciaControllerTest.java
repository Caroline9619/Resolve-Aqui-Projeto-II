
package br.com.resolveaqui.api.controller;

import br.com.resolveaqui.api.dto.HistoricoOcorrenciaResponseDTO;
import br.com.resolveaqui.api.repository.SolicitacaoExclusaoRepository;
import br.com.resolveaqui.api.repository.UsuarioRepository;
import br.com.resolveaqui.api.security.JwtService;
import br.com.resolveaqui.api.security.SecurityConfig;
import br.com.resolveaqui.api.service.HistoricoOcorrenciaService;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(HistoricoOcorrenciaController.class)
@Import(SecurityConfig.class)
class HistoricoOcorrenciaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private HistoricoOcorrenciaService historicoService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UsuarioRepository usuarioRepository;

    @MockitoBean
    private SolicitacaoExclusaoRepository solicitacaoExclusaoRepository;

    private HistoricoOcorrenciaResponseDTO criarResposta() {
        return new HistoricoOcorrenciaResponseDTO(
                1L,
                "RA-2026-000001",
                LocalDateTime.of(2026, 12, 22, 14, 0),
                "SERVIDOR",
                "Ocorrência analisada",
                "EM_ANALISE"
        );
    }

    @Test
    void deveConsultarHistoricoPorProtocolo() throws Exception {
        when(historicoService.consultarPorProtocolo("RA-2026-000001"))
                .thenReturn(List.of(criarResposta()));

        mockMvc.perform(get("/api/historico/RA-2026-000001")
                        .with(user("servidor").roles("SERVIDOR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].protocolo")
                        .value("RA-2026-000001"))
                .andExpect(jsonPath("$[0].perfil").value("SERVIDOR"))
                .andExpect(jsonPath("$[0].acaoRealizada")
                        .value("Ocorrência analisada"))
                .andExpect(jsonPath("$[0].statusFinal").value("EM_ANALISE"));
    }

    @Test
    void deveRetornarListaVaziaQuandoNaoHouverHistorico() throws Exception {
        when(historicoService.consultarPorProtocolo("RA-2026-000002"))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/historico/RA-2026-000002")
                        .with(user("servidor").roles("SERVIDOR")))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void deveConsultarComProtocoloInformadoNaUrl() throws Exception {
        when(historicoService.consultarPorProtocolo("RA-2026-000003"))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/historico/RA-2026-000003")
                        .with(user("servidor").roles("SERVIDOR")))
                .andExpect(status().isOk());

        verify(historicoService)
                .consultarPorProtocolo("RA-2026-000003");
    }
}
