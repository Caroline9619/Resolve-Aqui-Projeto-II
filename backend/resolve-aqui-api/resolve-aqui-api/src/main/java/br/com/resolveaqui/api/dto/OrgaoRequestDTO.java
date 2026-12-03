
package br.com.resolveaqui.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;

public record OrgaoRequestDTO(

        @NotBlank(message = "Nome da instituição é obrigatório")
        String nome,

        @NotBlank(message = "Tipo de instituição é obrigatório")
        String secretaria,

        String descricao,

        String responsavel,

        String telefone,

        @Email(message = "Informe um e-mail válido")
        String email,

        String endereco

) {
}
