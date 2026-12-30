
package br.com.resolveaqui.api.controller;

import br.com.resolveaqui.api.dto.OrgaoRequestDTO;
import br.com.resolveaqui.api.dto.OrgaoResponseDTO;
import br.com.resolveaqui.api.service.OrgaoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orgaos")
@Tag(
    name = "Órgãos municipais",
    description = "Gerenciamento das instituições responsáveis pelo atendimento das ocorrências."
)
public class OrgaoController {

    private final OrgaoService service;

    public OrgaoController(OrgaoService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(
        summary = "Cadastrar órgão municipal",
        description = "Cadastra uma nova instituição responsável pelo atendimento das ocorrências. Operação exclusiva do gestor."
    )
    public ResponseEntity<OrgaoResponseDTO> cadastrar(
            @Valid @RequestBody OrgaoRequestDTO dto) {

        OrgaoResponseDTO orgao = service.cadastrar(dto);

        return ResponseEntity.ok(orgao);
    }

    @GetMapping
    @Operation(
        summary = "Listar órgãos municipais",
        description = "Retorna a lista de instituições cadastradas. Disponível para cidadãos, servidores e gestores."
    )
    public ResponseEntity<List<OrgaoResponseDTO>> listarTodos() {

        return ResponseEntity.ok(service.listarTodos());
    }

    @PutMapping("/{id}")
    @Operation(
        summary = "Editar órgão municipal",
        description = "Atualiza os dados de uma instituição cadastrada. Operação exclusiva do gestor."
    )
    public ResponseEntity<OrgaoResponseDTO> editar(
            @PathVariable Long id,
            @Valid @RequestBody OrgaoRequestDTO dto) {

        OrgaoResponseDTO orgao = service.editar(id, dto);

        return ResponseEntity.ok(orgao);
    }

    @DeleteMapping("/{id}")
    @Operation(
        summary = "Excluir órgão municipal",
        description = "Remove uma instituição cadastrada. Operação exclusiva do gestor."
    )
    public ResponseEntity<Void> excluir(@PathVariable Long id) {

        service.excluir(id);

        return ResponseEntity.noContent().build();
    }
}
