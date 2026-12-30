
package br.com.resolveaqui.api.controller;

import br.com.resolveaqui.api.dto.EncaminhamentoRequestDTO;
import br.com.resolveaqui.api.dto.EncaminhamentoResponseDTO;
import br.com.resolveaqui.api.service.EncaminhamentoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/encaminhamentos")
@Tag(
    name = "Encaminhamentos",
    description = "Registro e consulta dos encaminhamentos de ocorrências aos órgãos responsáveis."
)
public class EncaminhamentoController {

    private final EncaminhamentoService service;

    public EncaminhamentoController(
            EncaminhamentoService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(
        summary = "Registrar encaminhamento",
        description = "Encaminha uma ocorrência para o órgão responsável, registrando as informações do procedimento. Disponível para servidores e gestores."
    )
    public ResponseEntity<EncaminhamentoResponseDTO> cadastrar(
            @Valid @RequestBody EncaminhamentoRequestDTO dto) {

        EncaminhamentoResponseDTO encaminhamento =
                service.cadastrar(dto);

        return ResponseEntity.ok(encaminhamento);
    }

    @GetMapping
    @Operation(
        summary = "Listar encaminhamentos",
        description = "Retorna a lista de encaminhamentos registrados no sistema. Disponível para servidores e gestores."
    )
    public ResponseEntity<List<EncaminhamentoResponseDTO>> listarTodos() {

        return ResponseEntity.ok(service.listarTodos());
    }
}
