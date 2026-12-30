
package br.com.resolveaqui.api.controller;

import br.com.resolveaqui.api.dto.SolicitacaoExclusaoResponseDTO;
import br.com.resolveaqui.api.model.SolicitacaoExclusao;
import br.com.resolveaqui.api.model.Usuario;
import br.com.resolveaqui.api.service.SolicitacaoExclusaoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/solicitacoes-exclusao")
@Tag(
    name = "Solicitações de exclusão",
    description = "Gerenciamento das solicitações de exclusão de contas de usuários."
)
public class SolicitacaoExclusaoController {

    private final SolicitacaoExclusaoService service;

    public SolicitacaoExclusaoController(
            SolicitacaoExclusaoService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(
        summary = "Solicitar exclusão da conta",
        description = "Registra uma solicitação de exclusão de conta para o usuário autenticado. Disponível para todos os perfis."
    )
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
    @Operation(
        summary = "Listar solicitações de exclusão",
        description = "Retorna todas as solicitações de exclusão para análise da gestão. Acesso restrito ao perfil GESTOR."
    )
    public ResponseEntity<List<SolicitacaoExclusaoResponseDTO>> listarTodas() {
        return ResponseEntity.ok(service.listarTodas());
    }

    @PatchMapping("/{id}/decisao")
    @Operation(
        summary = "Analisar solicitação de exclusão",
        description = "Registra a decisão do gestor sobre uma solicitação de exclusão, podendo aprová-la ou recusá-la."
    )
    public ResponseEntity<SolicitacaoExclusaoResponseDTO> analisar(
            @Parameter(description = "Identificador da solicitação.", required = true)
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
