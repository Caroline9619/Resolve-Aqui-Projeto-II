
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

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<UsuarioResponseDTO> cadastrar(
            @Valid @RequestBody UsuarioRequestDTO dto) {

        UsuarioResponseDTO usuario = service.cadastrar(dto);

        return ResponseEntity.ok(usuario);
    }

    @PostMapping("/internos")
    public ResponseEntity<UsuarioResponseDTO> cadastrarInterno(
            @Valid @RequestBody UsuarioInternoRequestDTO dto) {

        UsuarioResponseDTO usuario = service.cadastrarInterno(dto);

        return ResponseEntity.ok(usuario);
    }

    @GetMapping
    public ResponseEntity<List<UsuarioResponseDTO>> listarTodos() {

        return ResponseEntity.ok(service.listarTodos());
    }

    @PostMapping("/primeiro-gestor")
    public ResponseEntity<UsuarioResponseDTO> cadastrarPrimeiroGestor(
            @Valid @RequestBody UsuarioInicialGestorRequestDTO dto,
            @RequestHeader("X-Cadastro-Inicial") String chave) {

        UsuarioResponseDTO usuario =
                service.cadastrarPrimeiroGestor(dto, chave);

        return ResponseEntity.ok(usuario);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(
            @Valid @RequestBody LoginRequestDTO dto) {

        LoginResponseDTO resposta = service.login(dto);

        return ResponseEntity.ok(resposta);
    }

    // Consultar os dados do próprio perfil
    @GetMapping("/me")
    public ResponseEntity<UsuarioResponseDTO> buscarMeuPerfil(
            @AuthenticationPrincipal Usuario usuario) {

        return ResponseEntity.ok(
                service.buscarMeuPerfil(usuario)
        );
    }

    // Atualizar os dados pessoais
    @PutMapping("/me")
    public ResponseEntity<LoginResponseDTO> atualizarMeuPerfil(
            @AuthenticationPrincipal Usuario usuario,
             @Valid @RequestBody AtualizarPerfilRequestDTO dto) {

        return ResponseEntity.ok(
                service.atualizarMeuPerfil(usuario, dto)
        );
    }

    // Alterar a própria senha
    @PutMapping("/me/senha")
    public ResponseEntity<Void> alterarMinhaSenha(
            @AuthenticationPrincipal Usuario usuario,
       @Valid    @RequestBody AlterarSenhaRequestDTO dto) {

        service.alterarMinhaSenha(usuario, dto);

        return ResponseEntity.noContent().build();
    }
}