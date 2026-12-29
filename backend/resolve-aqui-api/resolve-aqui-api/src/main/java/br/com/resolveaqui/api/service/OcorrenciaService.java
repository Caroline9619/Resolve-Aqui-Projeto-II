
package br.com.resolveaqui.api.service;

import br.com.resolveaqui.api.dto.OcorrenciaRequestDTO;
import br.com.resolveaqui.api.dto.OcorrenciaResponseDTO;
import br.com.resolveaqui.api.enums.Prioridade;
import br.com.resolveaqui.api.enums.StatusOcorrencia;
import br.com.resolveaqui.api.model.Ocorrencia;
import br.com.resolveaqui.api.model.Orgao;
import br.com.resolveaqui.api.model.Usuario;
import br.com.resolveaqui.api.repository.OcorrenciaRepository;
import br.com.resolveaqui.api.repository.OrgaoRepository;
import br.com.resolveaqui.api.repository.UsuarioRepository;
import br.com.resolveaqui.api.model.HistoricoOcorrencia;
import br.com.resolveaqui.api.repository.HistoricoOcorrenciaRepository;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OcorrenciaService {

    private final OcorrenciaRepository repository;
    private final UsuarioRepository usuarioRepository;
    private final OrgaoRepository orgaoRepository;
    private final HistoricoOcorrenciaRepository historicoRepository;
    private final NotificacaoEmailService notificacaoEmailService;

    public OcorrenciaService(
        OcorrenciaRepository repository,
        UsuarioRepository usuarioRepository,
        OrgaoRepository orgaoRepository,
        HistoricoOcorrenciaRepository historicoRepository,
        NotificacaoEmailService notificacaoEmailService) {

    this.repository = repository;
    this.usuarioRepository = usuarioRepository;
    this.orgaoRepository = orgaoRepository;
    this.historicoRepository = historicoRepository;
    this.notificacaoEmailService = notificacaoEmailService;
}

    @Transactional
    public OcorrenciaResponseDTO cadastrar(OcorrenciaRequestDTO dto) {

        Authentication autenticacao =
                SecurityContextHolder.getContext().getAuthentication();

        if (autenticacao == null || !autenticacao.isAuthenticated()
                || !(autenticacao.getPrincipal() instanceof Usuario)) {
            throw new IllegalArgumentException("Usuário não autenticado.");
        }

        Usuario usuarioAutenticado =
                (Usuario) autenticacao.getPrincipal();

        Usuario usuario = usuarioRepository.findById(
                usuarioAutenticado.getId()
        ).orElseThrow(() -> new IllegalArgumentException(
                "Usuário não encontrado."
        ));

List<Ocorrencia> semelhantes =
        repository.findByCategoriaIgnoreCaseAndLocalizacaoContainingIgnoreCase(
                dto.categoria(),
                dto.localizacao()
        );

boolean duplicada = semelhantes.stream()
        .anyMatch(ocorrencia ->
                ocorrencia.getStatus() != StatusOcorrencia.CONCLUIDA
                && normalizar(ocorrencia.getTitulo())
                        .equals(normalizar(dto.titulo()))
        );

if (duplicada) {
    throw new IllegalArgumentException(
            "Já existe uma ocorrência ativa com o mesmo título, categoria e localização."
    );
}

        Orgao orgao = null;

        if (dto.orgaoId() != null) {
            orgao = orgaoRepository.findById(dto.orgaoId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Órgão não encontrado."
                    ));
        }

        Prioridade prioridade = Prioridade.valueOf(
                dto.prioridade().toUpperCase()
        );

        Ocorrencia ocorrencia = new Ocorrencia(
                dto.titulo(),
                dto.descricao(),
                dto.categoria(),
                dto.localizacao(),
                dto.fotoVideo(),
                prioridade,
                StatusOcorrencia.REGISTRADA,
                usuario,
                orgao
        );

        // Primeiro salvamento: gera o ID e a data de registro.
        Ocorrencia ocorrenciaSalva = repository.save(ocorrencia);

        // Gera o protocolo utilizando o ano e o ID da ocorrência.
        String protocolo = String.format(
                "RA-%d-%06d",
                ocorrenciaSalva.getDataRegistro().getYear(),
                ocorrenciaSalva.getId()
        );

        ocorrenciaSalva.setProtocolo(protocolo);

               // Segundo salvamento: registra o protocolo no banco de dados.
ocorrenciaSalva = repository.save(ocorrenciaSalva);

// Registra a primeira movimentação no histórico.
HistoricoOcorrencia historico = new HistoricoOcorrencia(
        ocorrenciaSalva,
        "Cidadão",
        "Ocorrência registrada.",
        "Recebida"
);

historicoRepository.save(historico);

notificacaoEmailService.enviarEmail(
        usuario.getEmail(),
        "Ocorrência registrada - Resolve Aqui",
        "Olá, " + usuario.getNome() + "!\n\n"
                + "Sua ocorrência foi registrada com sucesso.\n"
                + "Protocolo: " + ocorrenciaSalva.getProtocolo() + "\n"
                + "Título: " + ocorrenciaSalva.getTitulo() + "\n"
                + "Status: Recebida\n\n"
                + "Você poderá acompanhar as atualizações pelo sistema Resolve Aqui."
);

return OcorrenciaResponseDTO.fromEntity(ocorrenciaSalva);
    }

    @Transactional(readOnly = true)
    public List<OcorrenciaResponseDTO> listarTodos() {

        return repository.findAll()
                .stream()
                .map(OcorrenciaResponseDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<OcorrenciaResponseDTO> listarMinhas() {

        Authentication autenticacao =
                SecurityContextHolder.getContext().getAuthentication();

        if (autenticacao == null || !autenticacao.isAuthenticated()
                || !(autenticacao.getPrincipal() instanceof Usuario)) {
            throw new IllegalArgumentException("Usuário não autenticado.");
        }

        Usuario usuario = (Usuario) autenticacao.getPrincipal();

        return repository.findByUsuarioId(usuario.getId())
                .stream()
                .map(OcorrenciaResponseDTO::fromEntity)
                .toList();
    }

    private String normalizar(String texto) {
    if (texto == null) {
        return "";
    }

    return texto.trim()
            .replaceAll("\\s+", " ")
            .toLowerCase();
}
}
