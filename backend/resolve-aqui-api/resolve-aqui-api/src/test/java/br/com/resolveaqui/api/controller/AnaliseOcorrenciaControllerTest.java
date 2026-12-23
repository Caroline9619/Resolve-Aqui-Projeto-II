
package br.com.resolveaqui.api.controller;

import br.com.resolveaqui.api.dto.AnaliseOcorrenciaRequestDTO;
import br.com.resolveaqui.api.dto.AnaliseOcorrenciaResponseDTO;
import br.com.resolveaqui.api.repository.SolicitacaoExclusaoRepository;
import br.com.resolveaqui.api.repository.UsuarioRepository;
import br.com.resolveaqui.api.security.JwtService;
import br.com.resolveaqui.api.security.SecurityConfig;
import br.com.resolveaqui.api.service.AnaliseOcorrenciaService;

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

@WebMvcTest(AnaliseOcorrenciaController.class)
@Import(SecurityConfig.class)
class AnaliseOcorrenciaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AnaliseOcorrenciaService analiseService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UsuarioRepository usuarioRepository;

    @MockitoBean
    private SolicitacaoExclusaoRepository solicitacaoExclusaoRepository;

    private AnaliseOcorrenciaResponseDTO criarResposta() {
        return new AnaliseOcorrenciaResponseDTO(
                1L,
                "Ocorrência analisada",
                "Análise realizada pela equipe",
                LocalDateTime.of(2026, 12, 22, 10, 0),
                1L,
                "Reparo necessário",
                "João Silva",
                LocalDate.of(2026, 12, 30),
                "ENCAMINHAR",
                "Necessita de equipe especializada"
        );
    }

    private String jsonValido() {
        return """
                {
                    "resultado": "Ocorrência analisada",
                    "observacao": "Análise realizada pela equipe",
                    "ocorrenciaId": 1,
                    "solucaoServidor": "Reparo necessário",
                    "profissionalResponsavel": "João Silva",
                    "prazoResolucao": "2026-12-30",
                    "decisao": "ENCAMINHAR",
                    "justificativaEncaminhamento": "Necessita de equipe especializada"
                }
                """;
    }

    @Test
    void deveCadastrarAnalise() throws Exception {
        when(analiseService.cadastrar(any(AnaliseOcorrenciaRequestDTO.class)))
                .thenReturn(criarResposta());

        mockMvc.perform(post("/api/analises")
                        .with(user("servidor").roles("SERVIDOR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonValido()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.resultado").value("Ocorrência analisada"))
                .andExpect(jsonPath("$.ocorrenciaId").value(1));
    }

    @Test
    void deveListarTodasAnalises() throws Exception {
        when(analiseService.listarTodos())
                .thenReturn(List.of(criarResposta()));

        mockMvc.perform(get("/api/analises")
                        .with(user("servidor").roles("SERVIDOR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].resultado").value("Ocorrência analisada"));
    }

    @Test
    void deveRejeitarCadastroComResultadoVazio() throws Exception {
        String json = """
                {
                    "resultado": "",
                    "ocorrenciaId": 1
                }
                """;

        mockMvc.perform(post("/api/analises")
                        .with(user("servidor").roles("SERVIDOR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRejeitarCadastroSemOcorrenciaId() throws Exception {
        String json = """
                {
                    "resultado": "Ocorrência analisada"
                }
                """;

        mockMvc.perform(post("/api/analises")
                        .with(user("servidor").roles("SERVIDOR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }
}
