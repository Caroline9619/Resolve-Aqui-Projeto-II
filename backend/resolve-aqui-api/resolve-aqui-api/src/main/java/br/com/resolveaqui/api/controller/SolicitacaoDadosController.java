
package br.com.resolveaqui.api.controller;

import java.util.List;
import java.util.Map;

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
public class SolicitacaoDadosController {

    private final SolicitacaoDadosService service;

    public SolicitacaoDadosController(
            SolicitacaoDadosService service) {
        this.service = service;
    }

    @PostMapping("/acesso")
    public ResponseEntity<SolicitacaoDadosResponseDTO> solicitarAcesso(
            @AuthenticationPrincipal Usuario usuario) {

        SolicitacaoDadosResponseDTO solicitacao =
                service.solicitarAcesso(usuario);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(solicitacao);
    }
    @GetMapping("/minhas")
    public ResponseEntity<List<SolicitacaoDadosResponseDTO>> listarMinhasSolicitacoes(
            @AuthenticationPrincipal Usuario usuario) {

        return ResponseEntity.ok(
                service.listarMinhasSolicitacoes(usuario)
        );
    }

    @GetMapping("/gestao")
    public ResponseEntity<List<SolicitacaoDadosResponseDTO>> listarTodas() {

        return ResponseEntity.ok(service.listarTodas());
    }

    @PatchMapping("/{id}/decisao")
    public ResponseEntity<SolicitacaoDadosResponseDTO> analisarSolicitacao(
            @PathVariable Long id,
            @RequestBody Map<String, String> dados) {

        String decisao = dados.get("decisao");

        return ResponseEntity.ok(
                service.analisarSolicitacao(id, decisao)
        );
    }
}