
package br.com.resolveaqui.api.controller;

import java.util.List;
import java.util.Map;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.resolveaqui.api.dto.SolicitacaoDadosResponseDTO;
import br.com.resolveaqui.api.model.Usuario;
import br.com.resolveaqui.api.service.SolicitacaoDadosService;

@RestController
@RequestMapping("/api/solicitacoes-dados")
@Tag(
    name = "Solicitações de acesso aos dados",
    description = "Gerenciamento de solicitações relacionadas ao acesso aos dados pessoais dos usuários."
)
public class SolicitacaoDadosController {

    private final SolicitacaoDadosService service;

    public SolicitacaoDadosController(
            SolicitacaoDadosService service) {
        this.service = service;
    }

    @PostMapping("/acesso")
    @Operation(
        summary = "Solicitar acesso aos dados pessoais",
        description = "Registra uma solicitação de acesso aos dados pessoais do usuário autenticado. Disponível para todos os perfis."
    )
    public ResponseEntity<SolicitacaoDadosResponseDTO> solicitarAcesso(
            @AuthenticationPrincipal Usuario usuario) {

        SolicitacaoDadosResponseDTO solicitacao =
                service.solicitarAcesso(usuario);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(solicitacao);
    }

    @GetMapping("/minhas")
    @Operation(
        summary = "Consultar minhas solicitações",
        description = "Lista as solicitações de acesso aos dados realizadas pelo usuário autenticado."
    )
    public ResponseEntity<List<SolicitacaoDadosResponseDTO>> listarMinhasSolicitacoes(
            @AuthenticationPrincipal Usuario usuario) {

        return ResponseEntity.ok(
                service.listarMinhasSolicitacoes(usuario)
        );
    }

    @GetMapping("/gestao")
    @Operation(
        summary = "Listar todas as solicitações",
        description = "Lista todas as solicitações de acesso aos dados para análise da gestão. Acesso restrito ao perfil GESTOR."
    )
    public ResponseEntity<List<SolicitacaoDadosResponseDTO>> listarTodas() {

        return ResponseEntity.ok(service.listarTodas());
    }

    @PatchMapping("/{id}/decisao")
    @Operation(
        summary = "Analisar solicitação de acesso aos dados",
        description = "Registra a decisão do gestor sobre uma solicitação, podendo aprová-la ou recusá-la."
    )
    public ResponseEntity<SolicitacaoDadosResponseDTO> analisarSolicitacao(
            @Parameter(description = "Identificador da solicitação.", required = true)
            @PathVariable Long id,
            @RequestBody Map<String, String> dados) {

        String decisao = dados.get("decisao");

        return ResponseEntity.ok(
                service.analisarSolicitacao(id, decisao)
        );
    }
}
