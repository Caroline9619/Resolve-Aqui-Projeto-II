
package br.com.resolveaqui.api.config;

import java.util.Collections;
import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springdoc.core.customizers.OpenApiCustomizer;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

@Configuration
public class OpenApiConfig {

    private static final String ESQUEMA_SEGURANCA = "bearerAuth";

    @Bean
    public OpenAPI resolveAquiOpenAPI() {

        return new OpenAPI()
            .info(new Info()
                .title("Resolve Aqui - Gestor de Demandas Municipais")
                .description(
                    "API REST para gerenciamento de demandas e ocorrências municipais. "
                    + "Permite registrar, acompanhar, analisar, encaminhar e concluir "
                    + "ocorrências, além de gerenciar usuários e solicitações."
                )
                .version("1.0.0")
            )
            .components(new Components()
                .addSecuritySchemes(ESQUEMA_SEGURANCA,
                    new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")
                        .description("Informe o token JWT para autenticação.")
                )
            );
    }

    @Bean
    public OpenApiCustomizer configurarSegurancaPorOperacao() {

        return openApi -> openApi.getPaths().forEach(
            (caminho, item) -> item.readOperationsMap().forEach(
                (metodo, operacao) -> {

                    boolean rotaPublica =
                        "POST".equals(metodo.name()) &&
                        (
                            "/api/usuarios".equals(caminho) ||
                            "/api/usuarios/login".equals(caminho) ||
                            "/api/usuarios/primeiro-gestor".equals(caminho)
                        );

                    if (rotaPublica) {

                        operacao.setSecurity(Collections.emptyList());

                    } else {

                        operacao.setSecurity(
                            List.of(
                                new SecurityRequirement()
                                    .addList(ESQUEMA_SEGURANCA)
                            )
                        );
                    }
                }
            )
        );
    }
}
