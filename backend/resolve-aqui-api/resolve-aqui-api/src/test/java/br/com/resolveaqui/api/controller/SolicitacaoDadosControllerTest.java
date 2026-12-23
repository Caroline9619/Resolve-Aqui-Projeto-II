
package br.com.resolveaqui.api.controller;

import br.com.resolveaqui.api.dto.SolicitacaoDadosResponseDTO;
import br.com.resolveaqui.api.model.Usuario;
import br.com.resolveaqui.api.service.SolicitacaoDadosService;
import br.com.resolveaqui.api.security.JwtService;
import br.com.resolveaqui.api.repository.UsuarioRepository;
import br.com.resolveaqui.api.repository.SolicitacaoExclusaoRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import br.com.resolveaqui.api.security.SecurityConfig;

@WebMvcTest(SolicitacaoDadosController.class)
@Import(SecurityConfig.class)
class SolicitacaoDadosControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SolicitacaoDadosService service;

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

    private SolicitacaoDadosResponseDTO criarResposta(
            Long id, String status) {

        return new SolicitacaoDadosResponseDTO(
                id,
                "ACESSO_DADOS",
                status,
                LocalDateTime.now()
        );
    }

    @Test
    void deveSolicitarAcessoAosDados() throws Exception {

        Usuario usuario = criarUsuario();

        when(service.solicitarAcesso(any()))
                .thenReturn(criarResposta(1L, "PENDENTE"));

        mockMvc.perform(post("/api/solicitacoes-dados/acesso")
                .with(authentication(
                        new UsernamePasswordAuthenticationToken(
                                usuario,
                                null,
                                List.of(new SimpleGrantedAuthority("ROLE_CIDADAO"))
                        )
                )))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("PENDENTE"));
    }

    @Test
    void deveListarMinhasSolicitacoes() throws Exception {

        Usuario usuario = criarUsuario();

        when(service.listarMinhasSolicitacoes(any()))
                .thenReturn(List.of(criarResposta(1L, "PENDENTE")));

        mockMvc.perform(get("/api/solicitacoes-dados/minhas")
                .with(authentication(
                        new UsernamePasswordAuthenticationToken(
                                usuario,
                                null,
                                List.of(new SimpleGrantedAuthority("ROLE_CIDADAO"))
                        )
                )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void deveListarTodasAsSolicitacoesComoGestor() throws Exception {

        when(service.listarTodas())
                .thenReturn(List.of(criarResposta(1L, "PENDENTE")));

        mockMvc.perform(get("/api/solicitacoes-dados/gestao")
                .with(user("gestor").roles("GESTOR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("PENDENTE"));
    }

    @Test
    void deveAprovarSolicitacao() throws Exception {

        when(service.analisarSolicitacao(1L, "APROVADA"))
                .thenReturn(criarResposta(1L, "APROVADA"));

        mockMvc.perform(patch("/api/solicitacoes-dados/1/decisao")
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

        when(service.analisarSolicitacao(2L, "RECUSADA"))
                .thenReturn(criarResposta(2L, "RECUSADA"));

        mockMvc.perform(patch("/api/solicitacoes-dados/2/decisao")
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
