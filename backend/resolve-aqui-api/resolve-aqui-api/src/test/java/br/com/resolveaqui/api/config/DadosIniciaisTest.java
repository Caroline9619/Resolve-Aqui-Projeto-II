
package br.com.resolveaqui.api.config;

import br.com.resolveaqui.api.model.Orgao;
import br.com.resolveaqui.api.model.PerfilUsuario;
import br.com.resolveaqui.api.model.Usuario;
import br.com.resolveaqui.api.repository.OrgaoRepository;
import br.com.resolveaqui.api.repository.UsuarioRepository;

import org.junit.jupiter.api.Test;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

import static org.mockito.Mockito.*;

class DadosIniciaisTest {

    private final DadosIniciais dadosIniciais = new DadosIniciais();

    @Test
    void deveCriarUsuariosEOrgaosQuandoNaoExistirem() throws Exception {

        UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
        OrgaoRepository orgaoRepository = mock(OrgaoRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);

        when(usuarioRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode("Teste@123")).thenReturn("senha-criptografada");
        when(orgaoRepository.findAll()).thenReturn(List.of());

        CommandLineRunner runner = dadosIniciais.cadastrarDadosDeTeste(
                usuarioRepository,
                orgaoRepository,
                passwordEncoder
        );

        runner.run();

        verify(usuarioRepository, times(2)).save(any(Usuario.class));
        verify(orgaoRepository, times(4)).save(any(Orgao.class));
    }

    @Test
    void naoDeveCriarUsuariosQuandoJaExistirem() throws Exception {

        UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
        OrgaoRepository orgaoRepository = mock(OrgaoRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);

        when(usuarioRepository.existsByEmail(anyString())).thenReturn(true);
        when(orgaoRepository.findAll()).thenReturn(List.of());

        CommandLineRunner runner = dadosIniciais.cadastrarDadosDeTeste(
                usuarioRepository,
                orgaoRepository,
                passwordEncoder
        );

        runner.run();

        verify(usuarioRepository, never()).save(any(Usuario.class));
        verify(orgaoRepository, times(4)).save(any(Orgao.class));
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void naoDeveCriarOrgaosQuandoJaExistirem() throws Exception {

        UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
        OrgaoRepository orgaoRepository = mock(OrgaoRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);

        when(usuarioRepository.existsByEmail(anyString())).thenReturn(true);

        when(orgaoRepository.findAll()).thenReturn(List.of(
                new Orgao(
                        "Polícia Militar",
                        "Segurança Pública",
                        "Responsável pelo atendimento de ocorrências relacionadas à segurança pública."
                ),
                new Orgao(
                        "Corpo de Bombeiros",
                        "Emergências e Salvamento",
                        "Responsável pelo atendimento de incêndios, acidentes, salvamentos e emergências."
                ),
                new Orgao(
                        "Concessionária de Energia Elétrica",
                        "Abastecimento de Energia",
                        "Responsável pela manutenção da rede elétrica e pelo fornecimento de energia."
                ),
                new Orgao(
                        "Concessionária de Abastecimento de Água",
                        "Abastecimento de Água",
                        "Responsável pelo fornecimento de água e manutenção da rede de abastecimento."
                )
        ));

        CommandLineRunner runner = dadosIniciais.cadastrarDadosDeTeste(
                usuarioRepository,
                orgaoRepository,
                passwordEncoder
        );

        runner.run();

        verify(orgaoRepository, never()).save(any(Orgao.class));
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }
}
