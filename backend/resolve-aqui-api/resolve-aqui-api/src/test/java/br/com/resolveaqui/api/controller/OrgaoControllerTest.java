
package br.com.resolveaqui.api.controller;

import br.com.resolveaqui.api.security.SecurityConfig;
import br.com.resolveaqui.api.dto.OrgaoRequestDTO;
import br.com.resolveaqui.api.dto.OrgaoResponseDTO;
import br.com.resolveaqui.api.model.Orgao;
import br.com.resolveaqui.api.repository.SolicitacaoExclusaoRepository;
import br.com.resolveaqui.api.repository.UsuarioRepository;
import br.com.resolveaqui.api.security.JwtAuthenticationFilter;
import br.com.resolveaqui.api.security.JwtService;
import br.com.resolveaqui.api.service.OrgaoService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrgaoController.class)
@Import(SecurityConfig.class)
class OrgaoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrgaoService orgaoService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UsuarioRepository usuarioRepository;

    @MockitoBean
    private SolicitacaoExclusaoRepository solicitacaoExclusaoRepository;

    private OrgaoResponseDTO criarResposta() {
        return new OrgaoResponseDTO(
                1L,
                "Secretaria de Obras",
                "Municipal",
                "Responsável por obras públicas",
                "João Silva",
                "86999999999",
                "obras@municipio.gov.br",
                "Centro"
        );
    }

    private String jsonValido() {
        return """
                {
                    "nome": "Secretaria de Obras",
                    "secretaria": "Municipal",
                    "descricao": "Responsável por obras públicas",
                    "responsavel": "João Silva",
                    "telefone": "86999999999",
                    "email": "obras@municipio.gov.br",
                    "endereco": "Centro"
                }
                """;
    }

    @Test
    void deveCadastrarOrgao() throws Exception {
        when(orgaoService.cadastrar(any(OrgaoRequestDTO.class)))
                .thenReturn(criarResposta());

        mockMvc.perform(post("/api/orgaos")
                        .with(user("gestor").roles("GESTOR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonValido()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Secretaria de Obras"));
    }

    @Test
    void deveListarOrgaos() throws Exception {
        when(orgaoService.listarTodos())
                .thenReturn(java.util.List.of(criarResposta()));

        mockMvc.perform(get("/api/orgaos")
                        .with(user("gestor").roles("GESTOR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Secretaria de Obras"));
    }

    @Test
    void deveEditarOrgao() throws Exception {
        when(orgaoService.editar(eq(1L), any(OrgaoRequestDTO.class)))
                .thenReturn(criarResposta());

        mockMvc.perform(put("/api/orgaos/1")
                        .with(user("gestor").roles("GESTOR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonValido()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Secretaria de Obras"));
    }

    @Test
    void deveExcluirOrgao() throws Exception {
        doNothing().when(orgaoService).excluir(1L);

        mockMvc.perform(delete("/api/orgaos/1")
                        .with(user("gestor").roles("GESTOR")))
                .andExpect(status().isNoContent());
    }

    @Test
    void deveRejeitarCadastroComNomeVazio() throws Exception {
        String json = """
                {
                    "nome": "",
                    "secretaria": "Municipal",
                    "email": "obras@municipio.gov.br"
                }
                """;

        mockMvc.perform(post("/api/orgaos")
                        .with(user("gestor").roles("GESTOR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRejeitarCadastroComSecretariaVazia() throws Exception {
        String json = """
                {
                    "nome": "Secretaria de Obras",
                    "secretaria": "",
                    "email": "obras@municipio.gov.br"
                }
                """;

        mockMvc.perform(post("/api/orgaos")
                        .with(user("gestor").roles("GESTOR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRejeitarCadastroComEmailInvalido() throws Exception {
        String json = """
                {
                    "nome": "Secretaria de Obras",
                    "secretaria": "Municipal",
                    "email": "email-invalido"
                }
                """;

        mockMvc.perform(post("/api/orgaos")
                        .with(user("gestor").roles("GESTOR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }
}

