
package br.com.resolveaqui.api.controller;

import br.com.resolveaqui.api.dto.HistoricoOcorrenciaResponseDTO;
import br.com.resolveaqui.api.service.HistoricoOcorrenciaService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/historico")
public class HistoricoOcorrenciaController {

    private final HistoricoOcorrenciaService service;

    public HistoricoOcorrenciaController(
            HistoricoOcorrenciaService service) {

        this.service = service;
    }

    @GetMapping("/{protocolo}")
    public ResponseEntity<List<HistoricoOcorrenciaResponseDTO>> consultar(
            @PathVariable String protocolo) {

        return ResponseEntity.ok(
                service.consultarPorProtocolo(protocolo)
        );
    }
}
