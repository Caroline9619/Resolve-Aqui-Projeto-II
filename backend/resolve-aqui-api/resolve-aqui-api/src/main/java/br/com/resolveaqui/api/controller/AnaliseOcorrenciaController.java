
package br.com.resolveaqui.api.controller;

import br.com.resolveaqui.api.dto.AnaliseOcorrenciaRequestDTO;
import br.com.resolveaqui.api.dto.AnaliseOcorrenciaResponseDTO;
import br.com.resolveaqui.api.service.AnaliseOcorrenciaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/analises")
@Tag(
    name = "Análises de ocorrências",
    description = "Análise, avaliação e decisão sobre as ocorrências registradas."
)
public class AnaliseOcorrenciaController {

    private final AnaliseOcorrenciaService service;

    public AnaliseOcorrenciaController(
            AnaliseOcorrenciaService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(
        summary = "Registrar análise de ocorrência",
        description = "Registra a análise de uma ocorrência, permitindo avaliar a situação e definir a decisão adequada. Disponível para servidores e gestores."
    )
    public ResponseEntity<AnaliseOcorrenciaResponseDTO> cadastrar(
            @Valid @RequestBody AnaliseOcorrenciaRequestDTO dto) {

        AnaliseOcorrenciaResponseDTO analise =
                service.cadastrar(dto);

        return ResponseEntity.ok(analise);
    }

    @GetMapping
    @Operation(
        summary = "Listar análises",
        description = "Retorna a lista de análises registradas no sistema. Disponível para servidores e gestores."
    )
    public ResponseEntity<List<AnaliseOcorrenciaResponseDTO>> listarTodos() {

        return ResponseEntity.ok(service.listarTodos());
    }
}
