
package br.com.resolveaqui.api.controller;

import br.com.resolveaqui.api.dto.AtendimentoRequestDTO;
import br.com.resolveaqui.api.dto.AtendimentoResponseDTO;
import br.com.resolveaqui.api.repository.SolicitacaoExclusaoRepository;
import br.com.resolveaqui.api.repository.UsuarioRepository;
import br.com.resolveaqui.api.security.JwtService;
import br.com.resolveaqui.api.security.SecurityConfig;
import br.com.resolveaqui.api.service.AtendimentoService;

import java.time.LocalDate;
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

@WebMvcTest(AtendimentoController.class)
@Import(SecurityConfig.class)
class AtendimentoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AtendimentoService atendimentoService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UsuarioRepository usuarioRepository;

    @MockitoBean
    private SolicitacaoExclusaoRepository solicitacaoExclusaoRepository;

    private AtendimentoResponseDTO criarResposta() {
        return new AtendimentoResponseDTO(
                1L,
                "Reparo realizado na via pública",
                LocalDateTime.of(2026, 12, 22, 11, 0),
                1L,
                "RESOLUCAO",
                "João Silva",
                LocalDate.of(2026, 12, 30),
                "João Silva"
        );
    }

    private String jsonValido() {
        return """
                {
                    "descricao": "Reparo realizado na via pública",
                    "ocorrenciaId": 1,
                    "tipoDecisao": "RESOLUCAO",
                    "profissionalResponsavel": "João Silva",
                    "prazoResolucao": "2026-12-30",
                    "registradoPor": "João Silva"
                }
                """;
    }

    @Test
    void deveCadastrarAtendimento() throws Exception {
        when(atendimentoService.cadastrar(any(AtendimentoRequestDTO.class)))
                .thenReturn(criarResposta());

        mockMvc.perform(post("/api/atendimentos")
                        .with(user("servidor").roles("SERVIDOR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonValido()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.descricao")
                        .value("Reparo realizado na via pública"))
                .andExpect(jsonPath("$.ocorrenciaId").value(1));
    }

    @Test
    void deveListarTodosAtendimentos() throws Exception {
        when(atendimentoService.listarTodos())
                .thenReturn(List.of(criarResposta()));

        mockMvc.perform(get("/api/atendimentos")
                        .with(user("servidor").roles("SERVIDOR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].descricao")
                        .value("Reparo realizado na via pública"));
    }

    @Test
    void deveRejeitarCadastroComDescricaoVazia() throws Exception {
        String json = """
                {
                    "descricao": "",
                    "ocorrenciaId": 1
                }
                """;

        mockMvc.perform(post("/api/atendimentos")
                        .with(user("servidor").roles("SERVIDOR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRejeitarCadastroSemOcorrenciaId() throws Exception {
        String json = """
                {
                    "descricao": "Reparo realizado na via pública"
                }
                """;

        mockMvc.perform(post("/api/atendimentos")
                        .with(user("servidor").roles("SERVIDOR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }
}
