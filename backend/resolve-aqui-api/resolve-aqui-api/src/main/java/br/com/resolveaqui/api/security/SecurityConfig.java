
package br.com.resolveaqui.api.security;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import org.springframework.beans.factory.annotation.Value;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }
    
@Value("${app.cors.allowed-origins:http://127.0.0.1:5500,http://localhost:5500}")
private List<String> origensPermitidas;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))

            .csrf(csrf -> csrf.disable())

            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            .authorizeHttpRequests(auth -> auth

        // Acesso público
.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
// Documentação Swagger/OpenAPI
.requestMatchers(
    "/swagger-ui/**",
    "/swagger-ui.html",
    "/v3/api-docs/**"
).permitAll()
.requestMatchers(HttpMethod.POST, "/api/usuarios").permitAll()
    .requestMatchers(HttpMethod.POST, "/api/usuarios/login").permitAll()
    .requestMatchers(HttpMethod.POST, "/api/usuarios/primeiro-gestor").permitAll()
    .requestMatchers("/h2-console/**").permitAll()
    .requestMatchers("/error").permitAll()

    // Cidadão, servidor e gestor
    .requestMatchers(HttpMethod.GET, "/api/orgaos").hasAnyRole("CIDADAO", "SERVIDOR", "GESTOR")

    // Cidadão
    .requestMatchers(HttpMethod.POST, "/api/ocorrencias").hasRole("CIDADAO")
    .requestMatchers(HttpMethod.GET, "/api/ocorrencias/minhas").hasRole("CIDADAO")

    // Servidor e gestor
    .requestMatchers("/api/analises/**").hasAnyRole("SERVIDOR", "GESTOR")
    .requestMatchers("/api/atendimentos/**").hasAnyRole("SERVIDOR", "GESTOR")
    .requestMatchers("/api/conclusoes/**").hasAnyRole("SERVIDOR", "GESTOR")
    .requestMatchers("/api/encaminhamentos/**").hasAnyRole("SERVIDOR", "GESTOR")
    .requestMatchers(HttpMethod.GET, "/api/ocorrencias").hasAnyRole("SERVIDOR", "GESTOR")

    
    
    // Edição do próprio perfil: cidadão, servidor e gestor
.requestMatchers(HttpMethod.GET, "/api/usuarios/me")
    .hasAnyRole("CIDADAO", "SERVIDOR", "GESTOR")

.requestMatchers(HttpMethod.PUT, "/api/usuarios/me")
    .hasAnyRole("CIDADAO", "SERVIDOR", "GESTOR")

.requestMatchers(HttpMethod.PUT, "/api/usuarios/me/senha")
    .hasAnyRole("CIDADAO", "SERVIDOR", "GESTOR")

// Demais operações de usuários: somente gestor
.requestMatchers("/api/usuarios/**").hasRole("GESTOR")
    .requestMatchers(HttpMethod.POST, "/api/orgaos").hasRole("GESTOR")
    .requestMatchers(HttpMethod.PUT, "/api/orgaos/**").hasRole("GESTOR")
    .requestMatchers(HttpMethod.DELETE, "/api/orgaos/**").hasRole("GESTOR")

   // Solicitação de exclusão: cidadão, servidor e gestor
.requestMatchers(HttpMethod.POST, "/api/solicitacoes-exclusao")
    .hasAnyRole("CIDADAO", "SERVIDOR", "GESTOR")
    
    // Consulta das solicitações: somente gestor
.requestMatchers(HttpMethod.GET, "/api/solicitacoes-exclusao/gestao")
    .hasRole("GESTOR")

// Decisão sobre exclusão: somente gestor
.requestMatchers(HttpMethod.PATCH, "/api/solicitacoes-exclusao/*/decisao")
    .hasRole("GESTOR")

// Solicitação de acesso aos dados pessoais
.requestMatchers(HttpMethod.POST, "/api/solicitacoes-dados/acesso")
    .hasAnyRole("CIDADAO", "SERVIDOR", "GESTOR")
    .requestMatchers(HttpMethod.GET, "/api/solicitacoes-dados/minhas")
    .hasAnyRole("CIDADAO", "SERVIDOR", "GESTOR")

// Consulta das solicitações de acesso: somente gestor
.requestMatchers(HttpMethod.GET, "/api/solicitacoes-dados/gestao")
    .hasRole("GESTOR")
    .requestMatchers(HttpMethod.PATCH, "/api/solicitacoes-dados/*/decisao")
    .hasRole("GESTOR")

// Demais rotas exigem autenticação
.anyRequest().authenticated()
)

            .headers(headers -> headers
                .frameOptions(frame -> frame.sameOrigin())
            )

            .formLogin(form -> form.disable())

            .httpBasic(basic -> basic.disable())

            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(origensPermitidas);

        configuration.setAllowedMethods(List.of(
            "GET", "POST", "PUT", "PATCH",
            "DELETE", "OPTIONS"
        ));

        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
            new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}
