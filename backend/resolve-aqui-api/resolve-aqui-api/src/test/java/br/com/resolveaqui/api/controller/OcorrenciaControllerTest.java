
package br.com.resolveaqui.api.controller;

import br.com.resolveaqui.api.dto.OcorrenciaRequestDTO;
import br.com.resolveaqui.api.dto.OcorrenciaResponseDTO;
import br.com.resolveaqui.api.enums.Prioridade;
import br.com.resolveaqui.api.enums.StatusOcorrencia;
import br.com.resolveaqui.api.repository.SolicitacaoExclusaoRepository;
import br.com.resolveaqui.api.repository.UsuarioRepository;
import br.com.resolveaqui.api.security.JwtService;
import br.com.resolveaqui.api.security.SecurityConfig;
import br.com.resolveaqui.api.service.OcorrenciaService;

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

@WebMvcTest(OcorrenciaController.class)
@Import(SecurityConfig.class)
class OcorrenciaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OcorrenciaService ocorrenciaService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UsuarioRepository usuarioRepository;

    @MockitoBean
    private SolicitacaoExclusaoRepository solicitacaoExclusaoRepository;

    private OcorrenciaResponseDTO criarResposta() {
        return new OcorrenciaResponseDTO(
                1L,
                "Buraco na rua",
                "Existe um buraco grande na via",
                "Infraestrutura",
                "Rua Central",
                null,
                Prioridade.ALTA,
                StatusOcorrencia.REGISTRADA,
                1L,
                null,
                "RA-2026-000001",
                LocalDateTime.of(2026, 12, 22, 10, 0)
        );
    }

    private String jsonValido() {
        return """
                {
                    "titulo": "Buraco na rua",
                    "descricao": "Existe um buraco grande na via",
                    "categoria": "Infraestrutura",
                    "localizacao": "Rua Central",
                    "fotoVideo": null,
                    "prioridade": "ALTA",
                    "orgaoId": null
                }
                """;
    }

    @Test
    void deveCadastrarOcorrencia() throws Exception {
        when(ocorrenciaService.cadastrar(any(OcorrenciaRequestDTO.class)))
                .thenReturn(criarResposta());

        mockMvc.perform(post("/api/ocorrencias")
                        .with(user("cidadao").roles("CIDADAO"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonValido()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.titulo").value("Buraco na rua"))
                .andExpect(jsonPath("$.protocolo").value("RA-2026-000001"));
    }

    @Test
    void deveListarTodasOcorrencias() throws Exception {
        when(ocorrenciaService.listarTodos())
                .thenReturn(List.of(criarResposta()));

        mockMvc.perform(get("/api/ocorrencias")
                        .with(user("servidor").roles("SERVIDOR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("Buraco na rua"));
    }

    @Test
    void deveListarMinhasOcorrencias() throws Exception {
        when(ocorrenciaService.listarMinhas())
                .thenReturn(List.of(criarResposta()));

        mockMvc.perform(get("/api/ocorrencias/minhas")
                        .with(user("cidadao").roles("CIDADAO")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].titulo").value("Buraco na rua"));
    }

    @Test
    void deveRejeitarCadastroComTituloVazio() throws Exception {
        String json = """
                {
                    "titulo": "",
                    "descricao": "Descrição da ocorrência",
                    "categoria": "Infraestrutura",
                    "localizacao": "Rua Central",
                    "prioridade": "ALTA"
                }
                """;

        mockMvc.perform(post("/api/ocorrencias")
                        .with(user("cidadao").roles("CIDADAO"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRejeitarCadastroComDescricaoVazia() throws Exception {
        String json = """
                {
                    "titulo": "Buraco na rua",
                    "descricao": "",
                    "categoria": "Infraestrutura",
                    "localizacao": "Rua Central",
                    "prioridade": "ALTA"
                }
                """;

        mockMvc.perform(post("/api/ocorrencias")
                        .with(user("cidadao").roles("CIDADAO"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRejeitarCadastroComCategoriaVazia() throws Exception {
        String json = """
                {
                    "titulo": "Buraco na rua",
                    "descricao": "Descrição da ocorrência",
                    "categoria": "",
                    "localizacao": "Rua Central",
                    "prioridade": "ALTA"
                }
                """;

        mockMvc.perform(post("/api/ocorrencias")
                        .with(user("cidadao").roles("CIDADAO"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRejeitarCadastroComLocalizacaoVazia() throws Exception {
        String json = """
                {
                    "titulo": "Buraco na rua",
                    "descricao": "Descrição da ocorrência",
                    "categoria": "Infraestrutura",
                    "localizacao": "",
                    "prioridade": "ALTA"
                }
                """;

        mockMvc.perform(post("/api/ocorrencias")
                        .with(user("cidadao").roles("CIDADAO"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRejeitarCadastroComPrioridadeVazia() throws Exception {
        String json = """
                {
                    "titulo": "Buraco na rua",
                    "descricao": "Descrição da ocorrência",
                    "categoria": "Infraestrutura",
                    "localizacao": "Rua Central",
                    "prioridade": ""
                }
                """;

        mockMvc.perform(post("/api/ocorrencias")
                        .with(user("cidadao").roles("CIDADAO"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }
}
