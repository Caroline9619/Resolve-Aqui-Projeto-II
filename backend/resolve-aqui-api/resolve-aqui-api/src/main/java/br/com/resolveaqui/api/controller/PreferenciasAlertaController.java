package br.com.resolveaqui.api.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import br.com.resolveaqui.api.dto.PreferenciasAlertaDTO;
import br.com.resolveaqui.api.model.Usuario;
import br.com.resolveaqui.api.service.PreferenciasAlertaService;

@RestController
@RequestMapping("/api/preferencias-alertas")
public class PreferenciasAlertaController {

    private final PreferenciasAlertaService service;

    public PreferenciasAlertaController(PreferenciasAlertaService service) {
        this.service = service;
    }

    @GetMapping
    public PreferenciasAlertaDTO buscar(
            @AuthenticationPrincipal Usuario usuario) {

        return service.buscarOuCriar(usuario);
    }

    @PutMapping
    public PreferenciasAlertaDTO salvar(
            @AuthenticationPrincipal Usuario usuario,
            @RequestBody PreferenciasAlertaDTO dto) {

        return service.salvar(usuario, dto);
    }
}