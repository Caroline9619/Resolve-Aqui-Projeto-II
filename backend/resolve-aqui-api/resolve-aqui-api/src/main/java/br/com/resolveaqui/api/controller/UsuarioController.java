package br.com.resolveaqui.api.controller;

import br.com.resolveaqui.api.dto.UsuarioRequestDTO;
import br.com.resolveaqui.api.dto.UsuarioResponseDTO;
import br.com.resolveaqui.api.service.UsuarioService;
import br.com.resolveaqui.api.dto.LoginRequestDTO;
import br.com.resolveaqui.api.dto.LoginResponseDTO;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import br.com.resolveaqui.api.dto.UsuarioInternoRequestDTO;
import br.com.resolveaqui.api.dto.UsuarioInicialGestorRequestDTO;

import java.util.List;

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
}