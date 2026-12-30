
package br.com.resolveaqui.api.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import br.com.resolveaqui.api.dto.PreferenciasAlertaDTO;
import br.com.resolveaqui.api.model.Usuario;
import br.com.resolveaqui.api.service.PreferenciasAlertaService;

@RestController
@RequestMapping("/api/preferencias-alertas")
@Tag(
    name = "Preferências de alertas",
    description = "Consulta e atualização das preferências de notificações dos usuários."
)
public class PreferenciasAlertaController {

    private final PreferenciasAlertaService service;

    public PreferenciasAlertaController(PreferenciasAlertaService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(
        summary = "Consultar preferências de alertas",
        description = "Consulta as preferências de alertas do usuário autenticado. Caso ainda não existam, elas serão criadas automaticamente."
    )
    public PreferenciasAlertaDTO buscar(
            @AuthenticationPrincipal Usuario usuario) {

        return service.buscarOuCriar(usuario);
    }

    @PutMapping
    @Operation(
        summary = "Atualizar preferências de alertas",
        description = "Salva as preferências de notificações do usuário autenticado."
    )
    public PreferenciasAlertaDTO salvar(
            @AuthenticationPrincipal Usuario usuario,
            @RequestBody PreferenciasAlertaDTO dto) {

        return service.salvar(usuario, dto);
    }
}
