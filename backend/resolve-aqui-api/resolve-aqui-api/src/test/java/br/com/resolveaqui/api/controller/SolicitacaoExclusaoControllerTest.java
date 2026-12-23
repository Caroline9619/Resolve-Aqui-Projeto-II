
package br.com.resolveaqui.api.controller;

import br.com.resolveaqui.api.dto.SolicitacaoExclusaoResponseDTO;
import br.com.resolveaqui.api.model.SolicitacaoExclusao;
import br.com.resolveaqui.api.model.Usuario;
import br.com.resolveaqui.api.repository.UsuarioRepository;
import br.com.resolveaqui.api.repository.SolicitacaoExclusaoRepository;
import br.com.resolveaqui.api.security.JwtService;
import br.com.resolveaqui.api.security.SecurityConfig;
import br.com.resolveaqui.api.service.SolicitacaoExclusaoService;
import org.springframework.test.util.ReflectionTestUtils;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SolicitacaoExclusaoController.class)
@Import(SecurityConfig.class)
class SolicitacaoExclusaoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SolicitacaoExclusaoService service;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UsuarioRepository usuarioRepository;

    @MockitoBean
    private SolicitacaoExclusaoRepository solicitacaoExclusaoRepository;

    private Usuario criarUsuario() {
        return new Usuario(
                "Maria",
                "maria@email.com",
                "12345678900",
                "86999999999",
                "senha"
        );
    }

    private SolicitacaoExclusao criarSolicitacao(
            Long id, String status) {

        SolicitacaoExclusao solicitacao =
                new SolicitacaoExclusao(criarUsuario(), "Motivo de teste");

        ReflectionTestUtils.setField(solicitacao, "id", id);
        solicitacao.setStatus(status);

        return solicitacao;
    }

    @Test
    void deveSolicitarExclusao() throws Exception {

        when(service.solicitar(any(), any()))
                .thenReturn(criarSolicitacao(1L, "PENDENTE"));

        mockMvc.perform(post("/api/solicitacoes-exclusao")
                .with(authentication(
                        new UsernamePasswordAuthenticationToken(
                                criarUsuario(),
                                null,
                                List.of(new SimpleGrantedAuthority("ROLE_CIDADAO"))
                        )
                ))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "motivo": "Não desejo mais utilizar o sistema."
                        }
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("PENDENTE"));
    }

    @Test
    void deveListarTodasAsSolicitacoesComoGestor() throws Exception {

        when(service.listarTodas())
                .thenReturn(List.of(
                        SolicitacaoExclusaoResponseDTO.fromEntity(
                                criarSolicitacao(1L, "PENDENTE")
                        )
                ));

        mockMvc.perform(get("/api/solicitacoes-exclusao/gestao")
                .with(user("gestor").roles("GESTOR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void deveAprovarSolicitacao() throws Exception {

        when(service.analisar(1L, "APROVADA"))
                .thenReturn(
                        SolicitacaoExclusaoResponseDTO.fromEntity(
                                criarSolicitacao(1L, "APROVADA")
                        )
                );

        mockMvc.perform(patch("/api/solicitacoes-exclusao/1/decisao")
                .with(user("gestor").roles("GESTOR"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "decisao": "APROVADA"
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APROVADA"));
    }

    @Test
    void deveRecusarSolicitacao() throws Exception {

        when(service.analisar(2L, "RECUSADA"))
                .thenReturn(
                        SolicitacaoExclusaoResponseDTO.fromEntity(
                                criarSolicitacao(2L, "RECUSADA")
                        )
                );

        mockMvc.perform(patch("/api/solicitacoes-exclusao/2/decisao")
                .with(user("gestor").roles("GESTOR"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "decisao": "RECUSADA"
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RECUSADA"));
    }
}
