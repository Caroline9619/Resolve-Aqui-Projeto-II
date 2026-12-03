package br.com.resolveaqui.api.dto;

import br.com.resolveaqui.api.model.PerfilUsuario;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UsuarioInternoRequestDTO(

        @NotBlank(message = "Nome é obrigatório")
        String nome,

        @NotBlank(message = "E-mail é obrigatório")
        @Email(message = "E-mail inválido")
        String email,

        @NotBlank(message = "CPF é obrigatório")
        String cpf,

        @NotBlank(message = "Celular é obrigatório")
        String celular,

        @NotBlank(message = "Senha é obrigatória")
        String senha,

        @NotNull(message = "Perfil é obrigatório")
        PerfilUsuario perfil

) {
}