
package br.com.resolveaqui.api.controller;

import br.com.resolveaqui.api.dto.EncaminhamentoRequestDTO;
import br.com.resolveaqui.api.dto.EncaminhamentoResponseDTO;
import br.com.resolveaqui.api.repository.SolicitacaoExclusaoRepository;
import br.com.resolveaqui.api.repository.UsuarioRepository;
import br.com.resolveaqui.api.security.JwtService;
import br.com.resolveaqui.api.security.SecurityConfig;
import br.com.resolveaqui.api.service.EncaminhamentoService;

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

@WebMvcTest(EncaminhamentoController.class)
@Import(SecurityConfig.class)
class EncaminhamentoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EncaminhamentoService encaminhamentoService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UsuarioRepository usuarioRepository;

    @MockitoBean
    private SolicitacaoExclusaoRepository solicitacaoExclusaoRepository;

    private EncaminhamentoResponseDTO criarResposta() {
        return new EncaminhamentoResponseDTO(
                1L,
                "Encaminhado para análise da Secretaria de Obras",
                LocalDateTime.of(2026, 12, 22, 12, 0),
                1L,
                1L
        );
    }

    private String jsonValido() {
        return """
                {
                    "observacao": "Encaminhado para análise da Secretaria de Obras",
                    "ocorrenciaId": 1,
                    "orgaoId": 1
                }
                """;
    }

    @Test
    void deveCadastrarEncaminhamento() throws Exception {
        when(encaminhamentoService.cadastrar(any(EncaminhamentoRequestDTO.class)))
                .thenReturn(criarResposta());

        mockMvc.perform(post("/api/encaminhamentos")
                        .with(user("servidor").roles("SERVIDOR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonValido()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.ocorrenciaId").value(1))
                .andExpect(jsonPath("$.orgaoId").value(1));
    }

    @Test
    void deveListarTodosEncaminhamentos() throws Exception {
        when(encaminhamentoService.listarTodos())
                .thenReturn(List.of(criarResposta()));

        mockMvc.perform(get("/api/encaminhamentos")
                        .with(user("servidor").roles("SERVIDOR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].observacao")
                        .value("Encaminhado para análise da Secretaria de Obras"));
    }

    @Test
    void deveRejeitarCadastroComObservacaoVazia() throws Exception {
        String json = """
                {
                    "observacao": "",
                    "ocorrenciaId": 1,
                    "orgaoId": 1
                }
                """;

        mockMvc.perform(post("/api/encaminhamentos")
                        .with(user("servidor").roles("SERVIDOR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRejeitarCadastroSemOcorrenciaId() throws Exception {
        String json = """
                {
                    "observacao": "Encaminhamento para análise",
                    "orgaoId": 1
                }
                """;

        mockMvc.perform(post("/api/encaminhamentos")
                        .with(user("servidor").roles("SERVIDOR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRejeitarCadastroSemOrgaoId() throws Exception {
        String json = """
                {
                    "observacao": "Encaminhamento para análise",
                    "ocorrenciaId": 1
                }
                """;

        mockMvc.perform(post("/api/encaminhamentos")
                        .with(user("servidor").roles("SERVIDOR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }
}
