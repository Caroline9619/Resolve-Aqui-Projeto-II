
package br.com.resolveaqui.api.controller;

import br.com.resolveaqui.api.dto.SolicitacaoExclusaoResponseDTO;
import br.com.resolveaqui.api.model.SolicitacaoExclusao;
import br.com.resolveaqui.api.model.Usuario;
import br.com.resolveaqui.api.service.SolicitacaoExclusaoService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/solicitacoes-exclusao")
public class SolicitacaoExclusaoController {

    private final SolicitacaoExclusaoService service;

    public SolicitacaoExclusaoController(
            SolicitacaoExclusaoService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<SolicitacaoExclusaoResponseDTO> solicitar(
            @AuthenticationPrincipal Usuario usuario,
            @RequestBody SolicitacaoExclusaoRequest request) {

        SolicitacaoExclusao solicitacao =
                service.solicitar(usuario, request.motivo());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(SolicitacaoExclusaoResponseDTO.fromEntity(solicitacao));
    }

    @GetMapping("/gestao")
    public ResponseEntity<List<SolicitacaoExclusaoResponseDTO>> listarTodas() {
        return ResponseEntity.ok(service.listarTodas());
    }

    @PatchMapping("/{id}/decisao")
    public ResponseEntity<SolicitacaoExclusaoResponseDTO> analisar(
            @PathVariable Long id,
            @RequestBody DecisaoExclusaoRequest request) {

        return ResponseEntity.ok(
                service.analisar(id, request.decisao()));
    }

    public record SolicitacaoExclusaoRequest(String motivo) {
    }

    public record DecisaoExclusaoRequest(String decisao) {
    }
}
