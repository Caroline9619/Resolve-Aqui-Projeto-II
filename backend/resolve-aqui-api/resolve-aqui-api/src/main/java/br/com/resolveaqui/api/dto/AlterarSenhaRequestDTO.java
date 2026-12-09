package br.com.resolveaqui.api.dto;

public record AlterarSenhaRequestDTO(
        String senhaAtual,
        String novaSenha
) {
}