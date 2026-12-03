package br.com.resolveaqui.api.service;

import java.util.List;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.resolveaqui.api.dto.LoginRequestDTO;
import br.com.resolveaqui.api.dto.LoginResponseDTO;
import br.com.resolveaqui.api.dto.UsuarioRequestDTO;
import br.com.resolveaqui.api.dto.UsuarioResponseDTO;
import br.com.resolveaqui.api.model.Usuario;
import br.com.resolveaqui.api.repository.UsuarioRepository;
import br.com.resolveaqui.api.security.JwtService;
import br.com.resolveaqui.api.dto.UsuarioInternoRequestDTO;
import br.com.resolveaqui.api.model.PerfilUsuario;
import org.springframework.beans.factory.annotation.Value;
import br.com.resolveaqui.api.dto.UsuarioInicialGestorRequestDTO;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;


@Service
public class UsuarioService {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Value("${app.cadastro-inicial.chave:}")
private String chaveCadastroInicial;

   public UsuarioService(
        UsuarioRepository repository,
        PasswordEncoder passwordEncoder,
        JwtService jwtService) {

    this.repository = repository;
    this.passwordEncoder = passwordEncoder;
    this.jwtService = jwtService;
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

    String token = jwtService.gerarToken(usuario);

return LoginResponseDTO.fromEntity(usuario, token);
}
}
