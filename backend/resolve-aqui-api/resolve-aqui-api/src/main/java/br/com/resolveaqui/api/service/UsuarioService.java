
package br.com.resolveaqui.api.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.resolveaqui.api.dto.AlterarSenhaRequestDTO;
import br.com.resolveaqui.api.dto.AtualizarPerfilRequestDTO;
import br.com.resolveaqui.api.dto.LoginRequestDTO;
import br.com.resolveaqui.api.dto.LoginResponseDTO;
import br.com.resolveaqui.api.dto.UsuarioInicialGestorRequestDTO;
import br.com.resolveaqui.api.dto.UsuarioInternoRequestDTO;
import br.com.resolveaqui.api.dto.UsuarioRequestDTO;
import br.com.resolveaqui.api.dto.UsuarioResponseDTO;
import br.com.resolveaqui.api.model.PerfilUsuario;
import br.com.resolveaqui.api.model.Usuario;
import br.com.resolveaqui.api.repository.UsuarioRepository;
import br.com.resolveaqui.api.security.JwtService;
import br.com.resolveaqui.api.repository.SolicitacaoExclusaoRepository;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Service
public class UsuarioService {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final SolicitacaoExclusaoRepository solicitacaoExclusaoRepository;

    @Value("${app.cadastro-inicial.chave:}")
    private String chaveCadastroInicial;

   public UsuarioService(
        UsuarioRepository repository,
        PasswordEncoder passwordEncoder,
        JwtService jwtService,
        SolicitacaoExclusaoRepository solicitacaoExclusaoRepository) {

    this.repository = repository;
    this.passwordEncoder = passwordEncoder;
    this.jwtService = jwtService;
    this.solicitacaoExclusaoRepository = solicitacaoExclusaoRepository;
}

    @Transactional
    public UsuarioResponseDTO cadastrar(UsuarioRequestDTO dto) {

        if (repository.existsByEmail(dto.email())) {
            throw new IllegalArgumentException("E-mail já cadastrado.");
        }

        if (repository.existsByCpf(dto.cpf())) {
            throw new IllegalArgumentException("CPF já cadastrado.");
        }

        String senhaCriptografada = passwordEncoder.encode(dto.senha());

        Usuario usuario = new Usuario(
                dto.nome(),
                dto.email(),
                dto.cpf(),
                dto.celular(),
                senhaCriptografada
        );

        Usuario usuarioSalvo = repository.save(usuario);

        return UsuarioResponseDTO.fromEntity(usuarioSalvo);
    }

    @Transactional
    public UsuarioResponseDTO cadastrarInterno(UsuarioInternoRequestDTO dto) {

        if (dto.perfil() == PerfilUsuario.CIDADAO) {
            throw new IllegalArgumentException(
                    "O cadastro interno permite apenas Servidor ou Gestor."
            );
        }

        if (repository.existsByEmail(dto.email())) {
            throw new IllegalArgumentException("E-mail já cadastrado.");
        }

        if (repository.existsByCpf(dto.cpf())) {
            throw new IllegalArgumentException("CPF já cadastrado.");
        }

        String senhaCriptografada = passwordEncoder.encode(dto.senha());

        Usuario usuario = new Usuario(
                dto.nome(),
                dto.email(),
                dto.cpf(),
                dto.celular(),
                senhaCriptografada
        );

        usuario.setPerfil(dto.perfil());

        Usuario usuarioSalvo = repository.save(usuario);

        return UsuarioResponseDTO.fromEntity(usuarioSalvo);
    }

    @Transactional
    public UsuarioResponseDTO cadastrarPrimeiroGestor(
            UsuarioInicialGestorRequestDTO dto,
            String chaveInformada) {

        if (repository.existsByPerfil(PerfilUsuario.GESTOR)) {
            throw new IllegalStateException(
                    "O cadastro inicial já foi realizado."
            );
        }

        if (chaveCadastroInicial == null || chaveCadastroInicial.isBlank()) {
            throw new IllegalStateException(
                    "A chave de cadastro inicial não está configurada."
            );
        }

        if (chaveInformada == null || !MessageDigest.isEqual(
                chaveCadastroInicial.getBytes(StandardCharsets.UTF_8),
                chaveInformada.getBytes(StandardCharsets.UTF_8))) {

            throw new IllegalArgumentException(
                    "Chave de cadastro inicial inválida."
            );
        }

        if (repository.existsByEmail(dto.email())) {
            throw new IllegalArgumentException("E-mail já cadastrado.");
        }

        if (repository.existsByCpf(dto.cpf())) {
            throw new IllegalArgumentException("CPF já cadastrado.");
        }

        String senhaCriptografada = passwordEncoder.encode(dto.senha());

        Usuario usuario = new Usuario(
                dto.nome(),
                dto.email(),
                dto.cpf(),
                dto.celular(),
                senhaCriptografada
        );

        usuario.setPerfil(PerfilUsuario.GESTOR);

        Usuario usuarioSalvo = repository.save(usuario);

        return UsuarioResponseDTO.fromEntity(usuarioSalvo);
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponseDTO> listarTodos() {

        return repository.findAll()
                .stream()
                .map(UsuarioResponseDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public LoginResponseDTO login(LoginRequestDTO dto) {

        String identificador = dto.identificador().trim();

        Optional<Usuario> usuarioEncontrado =
                repository.findByEmail(identificador);

        if (usuarioEncontrado.isEmpty()) {
            usuarioEncontrado = repository.findByCpf(identificador);
        }

        Usuario usuario = usuarioEncontrado.orElseThrow(
                () -> new IllegalArgumentException(
                        "E-mail, CPF ou senha inválidos."
                )
        );

        boolean senhaCorreta = passwordEncoder.matches(
                dto.senha(),
                usuario.getSenha()
        );

        if (!senhaCorreta) {
            throw new IllegalArgumentException(
                    "E-mail, CPF ou senha inválidos."
            );
        }

        boolean exclusaoAprovada =
        solicitacaoExclusaoRepository.existsByUsuarioIdAndStatus(
                usuario.getId(), "APROVADA");

if (exclusaoAprovada) {
    throw new IllegalArgumentException(
            "Esta conta está bloqueada devido à aprovação da solicitação de exclusão."
    );
}

        String token = jwtService.gerarToken(usuario);

        return LoginResponseDTO.fromEntity(usuario, token);
    }

    // Busca os dados do usuário autenticado
    @Transactional(readOnly = true)
    public UsuarioResponseDTO buscarMeuPerfil(Usuario usuarioAutenticado) {

        Usuario usuario = buscarUsuarioAutenticado(usuarioAutenticado);

        return UsuarioResponseDTO.fromEntity(usuario);
    }

    // Atualiza os dados pessoais do usuário autenticado
    @Transactional
    public LoginResponseDTO atualizarMeuPerfil(
            Usuario usuarioAutenticado,
            AtualizarPerfilRequestDTO dto) {

        Usuario usuario = buscarUsuarioAutenticado(usuarioAutenticado);

        if (dto.nome() == null || dto.nome().isBlank()
                || dto.email() == null || dto.email().isBlank()
                || dto.celular() == null || dto.celular().isBlank()) {

            throw new IllegalArgumentException(
                    "Preencha todos os campos obrigatórios."
            );
        }

        String novoEmail = dto.email().trim();

        if (repository.existsByEmailAndIdNot(
                novoEmail, usuario.getId())) {

            throw new IllegalArgumentException(
                    "Este e-mail já está cadastrado por outro usuário."
            );
        }

        usuario.setNome(dto.nome().trim());
        usuario.setEmail(novoEmail);
        usuario.setCelular(dto.celular().trim());

        Usuario usuarioAtualizado = repository.save(usuario);

        // Gera um novo token com o e-mail atualizado
        String novoToken = jwtService.gerarToken(usuarioAtualizado);

        return LoginResponseDTO.fromEntity(usuarioAtualizado, novoToken);
    }

    // Altera a senha do usuário autenticado
    @Transactional
    public void alterarMinhaSenha(
            Usuario usuarioAutenticado,
            AlterarSenhaRequestDTO dto) {

        Usuario usuario = buscarUsuarioAutenticado(usuarioAutenticado);

        if (dto.senhaAtual() == null || dto.senhaAtual().isBlank()
                || dto.novaSenha() == null || dto.novaSenha().isBlank()) {

            throw new IllegalArgumentException(
                    "Preencha a senha atual e a nova senha."
            );
        }

        if (!passwordEncoder.matches(
                dto.senhaAtual(), usuario.getSenha())) {

            throw new IllegalArgumentException(
                    "A senha atual está incorreta."
            );
        }

        if (dto.novaSenha().length() < 8) {
            throw new IllegalArgumentException(
                    "A nova senha deve ter pelo menos 8 caracteres."
            );
        }

        usuario.setSenha(passwordEncoder.encode(dto.novaSenha()));

        repository.save(usuario);
    }

    // Localiza novamente o usuário pelo ID autenticado
    private Usuario buscarUsuarioAutenticado(Usuario usuarioAutenticado) {

        if (usuarioAutenticado == null || usuarioAutenticado.getId() == null) {
            throw new IllegalArgumentException(
                    "Usuário não autenticado."
            );
        }

        return repository.findById(usuarioAutenticado.getId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Usuário não encontrado."
                ));
    }
}
