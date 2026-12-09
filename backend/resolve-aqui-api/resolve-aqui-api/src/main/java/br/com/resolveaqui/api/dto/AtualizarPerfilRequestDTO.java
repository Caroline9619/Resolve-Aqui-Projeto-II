package br.com.resolveaqui.api.dto;

public record AtualizarPerfilRequestDTO(
        String nome,
        String email,
        String celular
) {
}