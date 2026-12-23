
package br.com.resolveaqui.api.controller;

import br.com.resolveaqui.api.dto.*;
import br.com.resolveaqui.api.model.PerfilUsuario;
import br.com.resolveaqui.api.model.Usuario;
import br.com.resolveaqui.api.security.SecurityConfig;
import br.com.resolveaqui.api.service.UsuarioService;
import br.com.resolveaqui.api.repository.UsuarioRepository;
import br.com.resolveaqui.api.repository.SolicitacaoExclusaoRepository;
import br.com.resolveaqui.api.security.JwtService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import tools.jackson.databind.json.JsonMapper;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;

@WebMvcTest(UsuarioController.class)
@Import(SecurityConfig.class)
class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;
    private final JsonMapper objectMapper = JsonMapper.builder().build();

   
    @MockitoBean
private UsuarioService usuarioService;

@MockitoBean
private JwtService jwtService;

@MockitoBean
private UsuarioRepository usuarioRepository;

@MockitoBean
private SolicitacaoExclusaoRepository solicitacaoExclusaoRepository;

    @Test
    void deveCadastrarCidadao() throws Exception {
        UsuarioResponseDTO resposta = new UsuarioResponseDTO(
                1L, "Maria", "maria@email.com", "12345678900", "86999999999");

        when(usuarioService.cadastrar(any())).thenReturn(resposta);

        UsuarioRequestDTO dto = new UsuarioRequestDTO(
                "Maria", "maria@email.com", "12345678900",
                "86999999999", "Senha123");

        mockMvc.perform(post("/api/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Maria"))
                .andExpect(jsonPath("$.email").value("maria@email.com"))
                .andExpect(jsonPath("$.senha").doesNotExist());
    }

    @Test
    void naoDeveCadastrarComEmailInvalido() throws Exception {
        String json = """
                {
                  "nome": "Maria",
                  "email": "email-invalido",
                  "cpf": "12345678900",
                  "celular": "86999999999",
                  "senha": "Senha123"
                }
                """;

        mockMvc.perform(post("/api/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isBadRequest());

        verify(usuarioService, never()).cadastrar(any());
    }

    @Test
    void naoDeveCadastrarComSenhaMenorQueOitoCaracteres() throws Exception {
        String json = """
                {
                  "nome": "Maria",
                  "email": "maria@email.com",
                  "cpf": "12345678900",
                  "celular": "86999999999",
                  "senha": "1234567"
                }
                """;

        mockMvc.perform(post("/api/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isBadRequest());

        verify(usuarioService, never()).cadastrar(any());
    }

    @Test
    void deveRealizarLogin() throws Exception {
        LoginResponseDTO resposta = new LoginResponseDTO(
                1L, "Maria", "maria@email.com",
                PerfilUsuario.CIDADAO, "token-teste");

        when(usuarioService.login(any())).thenReturn(resposta);

        LoginRequestDTO dto = new LoginRequestDTO(
                "maria@email.com", "Senha123");

        mockMvc.perform(post("/api/usuarios/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("token-teste"))
                .andExpect(jsonPath("$.perfil").value("CIDADAO"));
    }

    @Test
    void naoDeveRealizarLoginSemIdentificador() throws Exception {
        String json = """
                {
                  "identificador": "",
                  "senha": "Senha123"
                }
                """;

        mockMvc.perform(post("/api/usuarios/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isBadRequest());

        verify(usuarioService, never()).login(any());
    }

    @Test
    void deveCadastrarPrimeiroGestor() throws Exception {
        UsuarioResponseDTO resposta = new UsuarioResponseDTO(
                1L, "Gestor", "gestor@email.com",
                "12345678900", "86999999999");

        when(usuarioService.cadastrarPrimeiroGestor(any(), eq("chave-teste")))
                .thenReturn(resposta);

        UsuarioInicialGestorRequestDTO dto =
                new UsuarioInicialGestorRequestDTO(
                        "Gestor", "gestor@email.com",
                        "12345678900", "86999999999", "Senha123");

        mockMvc.perform(post("/api/usuarios/primeiro-gestor")
                .header("X-Cadastro-Inicial", "chave-teste")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Gestor"));
    }

    @Test
    void deveCadastrarUsuarioInternoComoGestor() throws Exception {
        UsuarioResponseDTO resposta = new UsuarioResponseDTO(
                2L, "Servidor", "servidor@email.com",
                "12345678901", "86988888888");

        when(usuarioService.cadastrarInterno(any())).thenReturn(resposta);

        UsuarioInternoRequestDTO dto = new UsuarioInternoRequestDTO(
                "Servidor", "servidor@email.com",
                "12345678901", "86988888888",
                "Senha123", PerfilUsuario.SERVIDOR);

        mockMvc.perform(post("/api/usuarios/internos")
                .with(authentication(
        new UsernamePasswordAuthenticationToken(
                new Usuario(
                        "Gestor",
                        "gestor@email.com",
                        "12345678900",
                        "86999999999",
                        "senha123"
                ),
                null,
                List.of(new SimpleGrantedAuthority("ROLE_GESTOR"))
        )
))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Servidor"));
    }

    @Test
    void cidadaoNaoDeveCadastrarUsuarioInterno() throws Exception {
        UsuarioInternoRequestDTO dto = new UsuarioInternoRequestDTO(
                "Servidor", "servidor@email.com",
                "12345678901", "86988888888",
                "Senha123", PerfilUsuario.SERVIDOR);

        mockMvc.perform(post("/api/usuarios/internos")
                .with(user("cidadao").roles("CIDADAO"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isForbidden());

        verify(usuarioService, never()).cadastrarInterno(any());
    }

    @Test
void deveBuscarMeuPerfil() throws Exception {
    Usuario usuario = new Usuario(
            "Maria", "maria@email.com",
            "12345678900", "86999999999", "senha");

    usuario.setPerfil(PerfilUsuario.CIDADAO);

    when(usuarioService.buscarMeuPerfil(any())).thenReturn(
            new UsuarioResponseDTO(
                    1L, "Maria", "maria@email.com",
                    "12345678900", "86999999999"));

    mockMvc.perform(get("/api/usuarios/me")
            .with(authentication(
                    new UsernamePasswordAuthenticationToken(
                            usuario,
                            null,
                            List.of(new SimpleGrantedAuthority("ROLE_CIDADAO"))
                    )
            )))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nome").value("Maria"));
}
    @Test
    void naoDeveAcessarMeuPerfilSemAutenticacao() throws Exception {
        mockMvc.perform(get("/api/usuarios/me"))
                .andExpect(status().isForbidden());

        verify(usuarioService, never()).buscarMeuPerfil(any());
    }

    @Test
    void deveListarUsuariosComoGestor() throws Exception {
        when(usuarioService.listarTodos()).thenReturn(List.of(
                new UsuarioResponseDTO(
                        1L, "Maria", "maria@email.com",
                        "12345678900", "86999999999")));

        mockMvc.perform(get("/api/usuarios")
                .with(user("gestor").roles("GESTOR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Maria"));
    }

    @Test
    void cidadaoNaoDeveListarUsuarios() throws Exception {
        mockMvc.perform(get("/api/usuarios")
                .with(user("cidadao").roles("CIDADAO")))
                .andExpect(status().isForbidden());

        verify(usuarioService, never()).listarTodos();
    }

@Test
void deveAlterarMinhaSenha() throws Exception {

    Usuario usuario = new Usuario(
            "Maria",
            "maria@email.com",
            "12345678900",
            "86999999999",
            "senha-criptografada"
    );

    AlterarSenhaRequestDTO dto =
            new AlterarSenhaRequestDTO(
                    "SenhaAtual123!",
                    "NovaSenha123!"
            );

    mockMvc.perform(put("/api/usuarios/me/senha")
            .with(authentication(
                    new UsernamePasswordAuthenticationToken(
                            usuario,
                            null,
                            List.of(new SimpleGrantedAuthority("ROLE_CIDADAO"))
                    )
            ))
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isNoContent());

    verify(usuarioService).alterarMinhaSenha(
            any(Usuario.class),
            any(AlterarSenhaRequestDTO.class)
    );
}

@Test
void deveAtualizarMeuPerfil() throws Exception {

    Usuario usuario = new Usuario(
            "Maria",
            "maria@email.com",
            "12345678900",
            "86999999999",
            "senha-criptografada"
    );

    AtualizarPerfilRequestDTO dto =
            new AtualizarPerfilRequestDTO(
                    "Maria Atualizada",
                    "maria.nova@email.com",
                    "86988888888"
            );

    LoginResponseDTO resposta = new LoginResponseDTO(
            1L,
            "Maria Atualizada",
            "maria.nova@email.com",
            PerfilUsuario.CIDADAO,
            "token-teste"
    );

    when(usuarioService.atualizarMeuPerfil(
            any(Usuario.class),
            any(AtualizarPerfilRequestDTO.class)
    )).thenReturn(resposta);

    mockMvc.perform(put("/api/usuarios/me")
            .with(authentication(
                    new UsernamePasswordAuthenticationToken(
                            usuario,
                            null,
                            List.of(new SimpleGrantedAuthority("ROLE_CIDADAO"))
                    )
            ))
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nome").value("Maria Atualizada"))
            .andExpect(jsonPath("$.email").value("maria.nova@email.com"));

    verify(usuarioService).atualizarMeuPerfil(
            any(Usuario.class),
            any(AtualizarPerfilRequestDTO.class)
    );
}

}
