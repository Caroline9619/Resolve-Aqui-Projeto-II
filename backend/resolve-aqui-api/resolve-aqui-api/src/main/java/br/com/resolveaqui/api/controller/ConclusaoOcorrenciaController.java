
package br.com.resolveaqui.api.controller;

import br.com.resolveaqui.api.dto.ConclusaoOcorrenciaRequestDTO;
import br.com.resolveaqui.api.dto.ConclusaoOcorrenciaResponseDTO;
import br.com.resolveaqui.api.service.ConclusaoOcorrenciaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/conclusoes")
@Tag(
    name = "Conclusões de ocorrências",
    description = "Registro e consulta das conclusões das ocorrências municipais."
)
public class ConclusaoOcorrenciaController {

    private final ConclusaoOcorrenciaService service;

    public ConclusaoOcorrenciaController(
            ConclusaoOcorrenciaService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(
        summary = "Registrar conclusão de ocorrência",
        description = "Registra a conclusão de uma ocorrência após a realização das providências necessárias. Disponível para servidores e gestores."
    )
    public ResponseEntity<ConclusaoOcorrenciaResponseDTO> cadastrar(
            @Valid @RequestBody ConclusaoOcorrenciaRequestDTO dto) {

        ConclusaoOcorrenciaResponseDTO conclusao =
                service.cadastrar(dto);

        return ResponseEntity.ok(conclusao);
    }

    @GetMapping
    @Operation(
        summary = "Listar conclusões",
        description = "Retorna a lista de conclusões registradas no sistema. Disponível para servidores e gestores."
    )
    public ResponseEntity<List<ConclusaoOcorrenciaResponseDTO>> listarTodos() {

        return ResponseEntity.ok(service.listarTodos());
    }
}
