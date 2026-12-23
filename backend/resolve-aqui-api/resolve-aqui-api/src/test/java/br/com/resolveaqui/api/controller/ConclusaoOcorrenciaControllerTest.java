
package br.com.resolveaqui.api.controller;

import br.com.resolveaqui.api.dto.ConclusaoOcorrenciaRequestDTO;
import br.com.resolveaqui.api.dto.ConclusaoOcorrenciaResponseDTO;
import br.com.resolveaqui.api.repository.SolicitacaoExclusaoRepository;
import br.com.resolveaqui.api.repository.UsuarioRepository;
import br.com.resolveaqui.api.security.JwtService;
import br.com.resolveaqui.api.security.SecurityConfig;
import br.com.resolveaqui.api.service.ConclusaoOcorrenciaService;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ConclusaoOcorrenciaController.class)
@Import(SecurityConfig.class)
class ConclusaoOcorrenciaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ConclusaoOcorrenciaService conclusaoService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UsuarioRepository usuarioRepository;

    @MockitoBean
    private SolicitacaoExclusaoRepository solicitacaoExclusaoRepository;

    private ConclusaoOcorrenciaResponseDTO criarResposta() {
        return new ConclusaoOcorrenciaResponseDTO(
                1L,
                "Buraco na rua reparado e via liberada.",
                LocalDateTime.of(2026, 12, 22, 14, 0),
                1L
        );
    }

    private String jsonValido() {
        return """
                {
                    "resultado": "Buraco na rua reparado e via liberada.",
                    "ocorrenciaId": 1,
                    "concluidoPor": "João Silva"
                }
                """;
    }

    @Test
    void deveCadastrarConclusao() throws Exception {
        when(conclusaoService.cadastrar(any(ConclusaoOcorrenciaRequestDTO.class)))
                .thenReturn(criarResposta());

        mockMvc.perform(post("/api/conclusoes")
                        .with(user("servidor").roles("SERVIDOR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonValido()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.resultado")
                        .value("Buraco na rua reparado e via liberada."))
                .andExpect(jsonPath("$.ocorrenciaId").value(1));
    }

    @Test
    void deveListarTodasConclusoes() throws Exception {
        when(conclusaoService.listarTodos())
                .thenReturn(List.of(criarResposta()));

        mockMvc.perform(get("/api/conclusoes")
                        .with(user("servidor").roles("SERVIDOR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].resultado")
                        .value("Buraco na rua reparado e via liberada."));
    }

    @Test
    void deveRejeitarCadastroComResultadoVazio() throws Exception {
        String json = """
                {
                    "resultado": "",
                    "ocorrenciaId": 1,
                    "concluidoPor": "João Silva"
                }
                """;

        mockMvc.perform(post("/api/conclusoes")
                        .with(user("servidor").roles("SERVIDOR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRejeitarCadastroSemOcorrenciaId() throws Exception {
        String json = """
                {
                    "resultado": "Ocorrência resolvida",
                    "concluidoPor": "João Silva"
                }
                """;

        mockMvc.perform(post("/api/conclusoes")
                        .with(user("servidor").roles("SERVIDOR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRejeitarCadastroSemResponsavel() throws Exception {
        String json = """
                {
                    "resultado": "Ocorrência resolvida",
                    "ocorrenciaId": 1,
                    "concluidoPor": ""
                }
                """;

        mockMvc.perform(post("/api/conclusoes")
                        .with(user("servidor").roles("SERVIDOR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }
}
