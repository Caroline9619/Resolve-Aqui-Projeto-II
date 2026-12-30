
package br.com.resolveaqui.api.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import br.com.resolveaqui.api.dto.AlterarSenhaRequestDTO;
import br.com.resolveaqui.api.dto.AtualizarPerfilRequestDTO;
import br.com.resolveaqui.api.dto.LoginRequestDTO;
import br.com.resolveaqui.api.dto.LoginResponseDTO;
import br.com.resolveaqui.api.dto.UsuarioInicialGestorRequestDTO;
import br.com.resolveaqui.api.dto.UsuarioInternoRequestDTO;
import br.com.resolveaqui.api.dto.UsuarioRequestDTO;
import br.com.resolveaqui.api.dto.UsuarioResponseDTO;
import br.com.resolveaqui.api.model.Usuario;
import br.com.resolveaqui.api.service.UsuarioService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/usuarios")
@Tag(
    name = "Usuários",
    description = "Cadastro, autenticação e gerenciamento de usuários."
)
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(
        summary = "Cadastrar cidadão",
        description = "Realiza o cadastro de um novo cidadão no sistema.",
        security = {}
    )
    public ResponseEntity<UsuarioResponseDTO> cadastrar(
            @Valid @RequestBody UsuarioRequestDTO dto) {

        UsuarioResponseDTO usuario = service.cadastrar(dto);

        return ResponseEntity.ok(usuario);
    }

    @PostMapping("/internos")
    @Operation(
        summary = "Cadastrar usuário interno",
        description = "Cadastra um servidor ou outro usuário interno. A operação exige perfil de gestor."
    )
    public ResponseEntity<UsuarioResponseDTO> cadastrarInterno(
            @Valid @RequestBody UsuarioInternoRequestDTO dto) {

        UsuarioResponseDTO usuario = service.cadastrarInterno(dto);

        return ResponseEntity.ok(usuario);
    }

    @GetMapping
    @Operation(
        summary = "Listar usuários",
        description = "Retorna a lista de usuários cadastrados. A operação exige perfil de gestor."
    )
    public ResponseEntity<List<UsuarioResponseDTO>> listarTodos() {

        return ResponseEntity.ok(service.listarTodos());
    }

    @PostMapping("/primeiro-gestor")
    @Operation(
        summary = "Cadastrar primeiro gestor",
        description = "Realiza o cadastro inicial do gestor, utilizando a chave de cadastro configurada no sistema.",
        security = {}
    )
    public ResponseEntity<UsuarioResponseDTO> cadastrarPrimeiroGestor(
            @Valid @RequestBody UsuarioInicialGestorRequestDTO dto,
            @Parameter(
                description = "Chave de cadastro inicial configurada no backend.",
                required = true,
                in = ParameterIn.HEADER
            )
            @RequestHeader("X-Cadastro-Inicial") String chave) {

        UsuarioResponseDTO usuario =
                service.cadastrarPrimeiroGestor(dto, chave);

        return ResponseEntity.ok(usuario);
    }

    @PostMapping("/login")
    @Operation(
        summary = "Realizar login",
        description = "Autentica o usuário e retorna os dados de acesso, incluindo o token JWT.",
        security = {}
    )
    public ResponseEntity<LoginResponseDTO> login(
            @Valid @RequestBody LoginRequestDTO dto) {

        LoginResponseDTO resposta = service.login(dto);

        return ResponseEntity.ok(resposta);
    }

    @GetMapping("/me")
    @Operation(
        summary = "Consultar meu perfil",
        description = "Retorna os dados do perfil do usuário autenticado."
    )
    public ResponseEntity<UsuarioResponseDTO> buscarMeuPerfil(
            @AuthenticationPrincipal Usuario usuario) {

        return ResponseEntity.ok(
                service.buscarMeuPerfil(usuario)
        );
    }

    @PutMapping("/me")
    @Operation(
        summary = "Atualizar meu perfil",
        description = "Permite atualizar os dados pessoais do usuário autenticado."
    )
    public ResponseEntity<LoginResponseDTO> atualizarMeuPerfil(
            @AuthenticationPrincipal Usuario usuario,
            @Valid @RequestBody AtualizarPerfilRequestDTO dto) {

        return ResponseEntity.ok(
                service.atualizarMeuPerfil(usuario, dto)
        );
    }

    @PutMapping("/me/senha")
    @Operation(
        summary = "Alterar minha senha",
        description = "Permite alterar a senha do usuário autenticado."
    )
    public ResponseEntity<Void> alterarMinhaSenha(
            @AuthenticationPrincipal Usuario usuario,
            @Valid @RequestBody AlterarSenhaRequestDTO dto) {

        service.alterarMinhaSenha(usuario, dto);

        return ResponseEntity.noContent().build();
    }
}
