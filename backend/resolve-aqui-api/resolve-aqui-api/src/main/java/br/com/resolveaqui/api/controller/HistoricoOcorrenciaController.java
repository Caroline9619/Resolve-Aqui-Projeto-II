
package br.com.resolveaqui.api.controller;

import br.com.resolveaqui.api.dto.HistoricoOcorrenciaResponseDTO;
import br.com.resolveaqui.api.service.HistoricoOcorrenciaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/historico")
@Tag(
    name = "Histórico de ocorrências",
    description = "Consulta do histórico de movimentações das ocorrências municipais."
)
public class HistoricoOcorrenciaController {

    private final HistoricoOcorrenciaService service;

    public HistoricoOcorrenciaController(
            HistoricoOcorrenciaService service) {

        this.service = service;
    }

    @GetMapping("/{protocolo}")
    @Operation(
        summary = "Consultar histórico da ocorrência",
        description = "Retorna o histórico de movimentações de uma ocorrência, identificado pelo seu protocolo. Exige autenticação."
    )
    public ResponseEntity<List<HistoricoOcorrenciaResponseDTO>> consultar(
            @Parameter(
                description = "Protocolo de identificação da ocorrência. Exemplo: RA-2026-000001.",
                required = true
            )
            @PathVariable String protocolo) {

        return ResponseEntity.ok(
                service.consultarPorProtocolo(protocolo)
        );
    }
}
