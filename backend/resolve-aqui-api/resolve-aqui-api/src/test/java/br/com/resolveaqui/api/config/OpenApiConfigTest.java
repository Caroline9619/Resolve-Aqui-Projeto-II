
package br.com.resolveaqui.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.Paths;
import io.swagger.v3.oas.models.security.SecurityRequirement;

import org.junit.jupiter.api.Test;
import org.springdoc.core.customizers.OpenApiCustomizer;

import static org.junit.jupiter.api.Assertions.*;

class OpenApiConfigTest {

    private final OpenApiConfig config = new OpenApiConfig();

    @Test
    void deveConfigurarInformacoesDaApiESeguranca() {

        OpenAPI openAPI = config.resolveAquiOpenAPI();

        assertNotNull(openAPI);
        assertEquals(
                "Resolve Aqui - Gestor de Demandas Municipais",
                openAPI.getInfo().getTitle()
        );
        assertEquals("1.0.0", openAPI.getInfo().getVersion());

        assertNotNull(openAPI.getComponents());
        assertNotNull(
                openAPI.getComponents()
                        .getSecuritySchemes()
                        .get("bearerAuth")
        );

        assertEquals(
                "bearer",
                openAPI.getComponents()
                        .getSecuritySchemes()
                        .get("bearerAuth")
                        .getScheme()
        );
    }

    @Test
    void deveDeixarEndpointsPublicosSemAutenticacao() {

        OpenApiCustomizer customizer =
                config.configurarSegurancaPorOperacao();

        OpenAPI openAPI = criarOpenAPIComRotas();

        customizer.customise(openAPI);

        assertTrue(
                openAPI.getPaths()
                        .get("/api/usuarios")
                        .getPost()
                        .getSecurity()
                        .isEmpty()
        );

        assertTrue(
                openAPI.getPaths()
                        .get("/api/usuarios/login")
                        .getPost()
                        .getSecurity()
                        .isEmpty()
        );

        assertTrue(
                openAPI.getPaths()
                        .get("/api/usuarios/primeiro-gestor")
                        .getPost()
                        .getSecurity()
                        .isEmpty()
        );
    }

    @Test
    void deveExigirAutenticacaoNosDemaisEndpoints() {

        OpenApiCustomizer customizer =
                config.configurarSegurancaPorOperacao();

        OpenAPI openAPI = criarOpenAPIComRotas();

        customizer.customise(openAPI);

        assertSegurancaConfigurada(
                openAPI.getPaths()
                        .get("/api/usuarios/me")
                        .getGet()
        );

        assertSegurancaConfigurada(
                openAPI.getPaths()
                        .get("/api/usuarios")
                        .getGet()
        );

        assertSegurancaConfigurada(
                openAPI.getPaths()
                        .get("/api/usuarios/internos")
                        .getPost()
        );

        assertSegurancaConfigurada(
                openAPI.getPaths()
                        .get("/api/usuarios/login")
                        .getGet()
        );
    }

    private OpenAPI criarOpenAPIComRotas() {

        OpenAPI openAPI = new OpenAPI();
        Paths paths = new Paths();

        adicionarRota(paths, "/api/usuarios", "POST");
        adicionarRota(paths, "/api/usuarios", "GET");
        adicionarRota(paths, "/api/usuarios/login", "POST");
        adicionarRota(paths, "/api/usuarios/login", "GET");
        adicionarRota(paths, "/api/usuarios/primeiro-gestor", "POST");
        adicionarRota(paths, "/api/usuarios/me", "GET");
        adicionarRota(paths, "/api/usuarios/internos", "POST");

        openAPI.setPaths(paths);

        return openAPI;
    }

    private void adicionarRota(
            Paths paths,
            String caminho,
            String metodo) {

        PathItem item = paths.computeIfAbsent(
                caminho,
                chave -> new PathItem()
        );

        Operation operation = new Operation();

        if ("GET".equals(metodo)) {
            item.setGet(operation);
        } else if ("POST".equals(metodo)) {
            item.setPost(operation);
        }
    }

    private void assertSegurancaConfigurada(Operation operation) {

        assertNotNull(operation.getSecurity());
        assertFalse(operation.getSecurity().isEmpty());

        SecurityRequirement requisito =
                operation.getSecurity().get(0);

        assertTrue(requisito.containsKey("bearerAuth"));
    }
}
