
package br.com.resolveaqui.api.controller;

import br.com.resolveaqui.api.dto.AtendimentoRequestDTO;
import br.com.resolveaqui.api.dto.AtendimentoResponseDTO;
import br.com.resolveaqui.api.service.AtendimentoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/atendimentos")
@Tag(
    name = "Atendimentos",
    description = "Registro e consulta dos atendimentos das ocorrências municipais."
)
public class AtendimentoController {

    private final AtendimentoService service;

    public AtendimentoController(AtendimentoService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(
        summary = "Registrar atendimento",
        description = "Registra o atendimento de uma ocorrência, documentando as providências realizadas. Disponível para servidores e gestores."
    )
    public ResponseEntity<AtendimentoResponseDTO> cadastrar(
            @Valid @RequestBody AtendimentoRequestDTO dto) {

        AtendimentoResponseDTO atendimento =
                service.cadastrar(dto);

        return ResponseEntity.ok(atendimento);
    }

    @GetMapping
    @Operation(
        summary = "Listar atendimentos",
        description = "Retorna a lista de atendimentos registrados no sistema. Disponível para servidores e gestores."
    )
    public ResponseEntity<List<AtendimentoResponseDTO>> listarTodos() {

        return ResponseEntity.ok(service.listarTodos());
    }
}
