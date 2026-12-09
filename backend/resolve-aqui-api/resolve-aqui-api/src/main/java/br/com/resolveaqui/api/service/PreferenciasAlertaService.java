package br.com.resolveaqui.api.service;

import org.springframework.stereotype.Service;

import br.com.resolveaqui.api.dto.PreferenciasAlertaDTO;
import br.com.resolveaqui.api.model.PreferenciasAlerta;
import br.com.resolveaqui.api.model.Usuario;
import br.com.resolveaqui.api.repository.PreferenciasAlertaRepository;

@Service
public class PreferenciasAlertaService {

    private final PreferenciasAlertaRepository repository;

    public PreferenciasAlertaService(PreferenciasAlertaRepository repository) {
        this.repository = repository;
    }

    public PreferenciasAlertaDTO buscarOuCriar(Usuario usuario) {

        PreferenciasAlerta preferencias = repository
                .findByUsuarioId(usuario.getId())
                .orElseGet(() -> repository.save(new PreferenciasAlerta(usuario)));

        return converterParaDTO(preferencias);
    }

    public PreferenciasAlertaDTO salvar(
            Usuario usuario,
            PreferenciasAlertaDTO dto) {

        PreferenciasAlerta preferencias = repository
                .findByUsuarioId(usuario.getId())
                .orElseGet(() -> new PreferenciasAlerta(usuario));

        preferencias.setAlertaRegistrada(dto.isAlertaRegistrada());
        preferencias.setAlertaAnalise(dto.isAlertaAnalise());
        preferencias.setAlertaEncaminhada(dto.isAlertaEncaminhada());
        preferencias.setAlertaAtendimento(dto.isAlertaAtendimento());
        preferencias.setAlertaConcluida(dto.isAlertaConcluida());
        preferencias.setAlertaVencimento(dto.isAlertaVencimento());
        preferencias.setAlertaAtraso(dto.isAlertaAtraso());

        return converterParaDTO(repository.save(preferencias));
    }

    private PreferenciasAlertaDTO converterParaDTO(
            PreferenciasAlerta preferencias) {

        PreferenciasAlertaDTO dto = new PreferenciasAlertaDTO();

        dto.setAlertaRegistrada(preferencias.isAlertaRegistrada());
        dto.setAlertaAnalise(preferencias.isAlertaAnalise());
        dto.setAlertaEncaminhada(preferencias.isAlertaEncaminhada());
        dto.setAlertaAtendimento(preferencias.isAlertaAtendimento());
        dto.setAlertaConcluida(preferencias.isAlertaConcluida());
        dto.setAlertaVencimento(preferencias.isAlertaVencimento());
        dto.setAlertaAtraso(preferencias.isAlertaAtraso());

        return dto;
    }
}