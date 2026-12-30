
package br.com.resolveaqui.api.controller;

import br.com.resolveaqui.api.dto.OcorrenciaRequestDTO;
import br.com.resolveaqui.api.dto.OcorrenciaResponseDTO;
import br.com.resolveaqui.api.service.OcorrenciaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ocorrencias")
@Tag(
    name = "Ocorrências",
    description = "Registro, consulta e acompanhamento de ocorrências municipais."
)
public class OcorrenciaController {

    private final OcorrenciaService service;

    public OcorrenciaController(OcorrenciaService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(
        summary = "Registrar ocorrência",
        description = "Permite ao cidadão registrar uma nova ocorrência municipal. Exige autenticação com perfil de cidadão."
    )
    public ResponseEntity<OcorrenciaResponseDTO> cadastrar(
            @Valid @RequestBody OcorrenciaRequestDTO dto) {

        OcorrenciaResponseDTO ocorrencia = service.cadastrar(dto);

        return ResponseEntity.ok(ocorrencia);
    }

    @GetMapping
    @Operation(
        summary = "Listar todas as ocorrências",
        description = "Retorna as ocorrências cadastradas no sistema. Disponível para servidores e gestores."
    )
    public ResponseEntity<List<OcorrenciaResponseDTO>> listarTodos() {
        return ResponseEntity.ok(service.listarTodos());
    }

    @GetMapping("/minhas")
    @Operation(
        summary = "Listar minhas ocorrências",
        description = "Retorna somente as ocorrências vinculadas ao cidadão autenticado."
    )
    public ResponseEntity<List<OcorrenciaResponseDTO>> listarMinhas() {
        return ResponseEntity.ok(service.listarMinhas());
    }
}
