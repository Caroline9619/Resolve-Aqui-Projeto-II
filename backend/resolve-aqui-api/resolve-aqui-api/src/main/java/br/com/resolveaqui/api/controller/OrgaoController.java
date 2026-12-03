
package br.com.resolveaqui.api.controller;

import br.com.resolveaqui.api.dto.OrgaoRequestDTO;
import br.com.resolveaqui.api.dto.OrgaoResponseDTO;
import br.com.resolveaqui.api.service.OrgaoService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orgaos")
public class OrgaoController {

    private final OrgaoService service;

    public OrgaoController(OrgaoService service) {
        this.service = service;
    }

    // CADASTRAR INSTITUIÇÃO
    @PostMapping
    public ResponseEntity<OrgaoResponseDTO> cadastrar(
            @Valid @RequestBody OrgaoRequestDTO dto) {

        OrgaoResponseDTO orgao = service.cadastrar(dto);

        return ResponseEntity.ok(orgao);
    }

    // LISTAR INSTITUIÇÕES
    @GetMapping
    public ResponseEntity<List<OrgaoResponseDTO>> listarTodos() {

        return ResponseEntity.ok(service.listarTodos());
    }

    // EDITAR INSTITUIÇÃO
    @PutMapping("/{id}")
    public ResponseEntity<OrgaoResponseDTO> editar(
            @PathVariable Long id,
            @Valid @RequestBody OrgaoRequestDTO dto) {

        OrgaoResponseDTO orgao = service.editar(id, dto);

        return ResponseEntity.ok(orgao);
    }

    // EXCLUIR INSTITUIÇÃO
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {

        service.excluir(id);

        return ResponseEntity.noContent().build();
    }
}
