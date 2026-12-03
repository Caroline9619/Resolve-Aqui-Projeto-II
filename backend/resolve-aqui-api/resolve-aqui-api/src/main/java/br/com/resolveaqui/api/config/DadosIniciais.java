
package br.com.resolveaqui.api.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import br.com.resolveaqui.api.model.PerfilUsuario;
import br.com.resolveaqui.api.model.Usuario;
import br.com.resolveaqui.api.model.Orgao;

import br.com.resolveaqui.api.repository.UsuarioRepository;
import br.com.resolveaqui.api.repository.OrgaoRepository;

@Configuration
@Profile("dev")
public class DadosIniciais {

    @Bean
    CommandLineRunner cadastrarDadosDeTeste(
            UsuarioRepository usuarioRepository,
            OrgaoRepository orgaoRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            // Usuários de teste
            
            criarUsuario(usuarioRepository, passwordEncoder,
                    "Servidor Municipal",
                    "servidor@resolveaqui.com",
                    "22233344455",
                    PerfilUsuario.SERVIDOR);

            criarUsuario(usuarioRepository, passwordEncoder,
                    "Cidadao de Teste",
                    "cidadao@resolveaqui.com",
                    "33344455566",
                    PerfilUsuario.CIDADAO);

            // Órgãos de teste
            
            // Órgãos e serviços externos de teste
            criarOrgao(orgaoRepository,
                    "Polícia Militar",
                    "Segurança Pública",
                    "Responsável pelo atendimento de ocorrências relacionadas à segurança pública.");

            criarOrgao(orgaoRepository,
                    "Corpo de Bombeiros",
                    "Emergências e Salvamento",
                    "Responsável pelo atendimento de incêndios, acidentes, salvamentos e emergências.");

            criarOrgao(orgaoRepository,
                    "Concessionária de Energia Elétrica",
                    "Abastecimento de Energia",
                    "Responsável pela manutenção da rede elétrica e pelo fornecimento de energia.");

            criarOrgao(orgaoRepository,
                    "Concessionária de Abastecimento de Água",
                    "Abastecimento de Água",
                    "Responsável pelo fornecimento de água e manutenção da rede de abastecimento.");

        };
    }

    private void criarUsuario(
            UsuarioRepository repository,
            PasswordEncoder passwordEncoder,
            String nome,
            String email,
            String cpf,
            PerfilUsuario perfil) {

        if (repository.existsByEmail(email)) {
            return;
        }

        Usuario usuario = new Usuario(
                nome,
                email,
                cpf,
                "86999999999",
                passwordEncoder.encode("Teste@123")
        );

        usuario.setPerfil(perfil);

        repository.save(usuario);
    }

    private void criarOrgao(
            OrgaoRepository repository,
            String nome,
            String secretaria,
            String descricao) {

        boolean existe = repository.findAll()
                .stream()
                .anyMatch(orgao ->
                        orgao.getNome().equalsIgnoreCase(nome));

        if (existe) {
            return;
        }

        Orgao orgao = new Orgao(
                nome,
                secretaria,
                descricao
        );

        repository.save(orgao);
    }
}
