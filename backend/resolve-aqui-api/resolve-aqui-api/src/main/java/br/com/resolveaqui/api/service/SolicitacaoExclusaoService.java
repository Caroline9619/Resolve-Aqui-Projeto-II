
package br.com.resolveaqui.api.service;

import br.com.resolveaqui.api.dto.SolicitacaoExclusaoResponseDTO;
import br.com.resolveaqui.api.model.SolicitacaoExclusao;
import br.com.resolveaqui.api.model.Usuario;
import br.com.resolveaqui.api.repository.SolicitacaoExclusaoRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SolicitacaoExclusaoService {

    private final SolicitacaoExclusaoRepository repository;
    private final NotificacaoEmailService notificacaoEmailService;

    public SolicitacaoExclusaoService(
        SolicitacaoExclusaoRepository repository,
        NotificacaoEmailService notificacaoEmailService) {

    this.repository = repository;
    this.notificacaoEmailService = notificacaoEmailService;
}
    @Transactional
    public SolicitacaoExclusao solicitar(
            Usuario usuario,
            String motivo) {

        if (usuario == null || usuario.getId() == null) {
            throw new IllegalArgumentException(
                    "Usuário não autenticado.");
        }

        if (repository.existsByUsuarioIdAndStatus(
                usuario.getId(), "PENDENTE")) {
            throw new IllegalArgumentException(
                    "Você já possui uma solicitação de exclusão pendente.");
        }

        if (motivo != null && motivo.length() > 1000) {
            throw new IllegalArgumentException(
                    "O motivo deve ter no máximo 1000 caracteres.");
        }

        SolicitacaoExclusao solicitacao =
                new SolicitacaoExclusao(usuario, motivo);

        SolicitacaoExclusao salva = repository.save(solicitacao);

notificacaoEmailService.enviarEmail(
        usuario.getEmail(),
        "Solicitação de exclusão recebida - Resolve Aqui",
        "Olá, " + usuario.getNome() + "!\n\n"
                + "Recebemos sua solicitação de exclusão da conta.\n"
                + "Status: Pendente\n\n"
                + "Sua solicitação será analisada pela Gestão Municipal."
);

return salva;
    }

    @Transactional(readOnly = true)
    public List<SolicitacaoExclusaoResponseDTO> listarTodas() {

        return repository.findAllByOrderByDataSolicitacaoDesc()
                .stream()
                .map(SolicitacaoExclusaoResponseDTO::fromEntity)
                .toList();
    }

    @Transactional
    public SolicitacaoExclusaoResponseDTO analisar(
            Long id,
            String decisao) {

        SolicitacaoExclusao solicitacao = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Solicitação não encontrada."));

        if (!"PENDENTE".equals(solicitacao.getStatus())) {
            throw new IllegalArgumentException(
                    "Esta solicitação já foi analisada.");
        }

        if (!"APROVADA".equals(decisao)
                && !"RECUSADA".equals(decisao)) {
            throw new IllegalArgumentException(
                    "Decisão inválida. Informe APROVADA ou RECUSADA.");
        }

        solicitacao.setStatus(decisao);

       SolicitacaoExclusao salva = repository.save(solicitacao);

String mensagem = "APROVADA".equals(decisao)
        ? "Sua solicitação de exclusão da conta foi aprovada."
        : "Sua solicitação de exclusão da conta foi recusada.";

notificacaoEmailService.enviarEmail(
        salva.getUsuario().getEmail(),
        "Resultado da solicitação de exclusão - Resolve Aqui",
        "Olá, " + salva.getUsuario().getNome() + "!\n\n"
                + mensagem + "\n"
                + "Status: " + decisao + "\n\n"
                + "Acesse o sistema Resolve Aqui para mais informações."
);

return SolicitacaoExclusaoResponseDTO.fromEntity(salva);
    }
}
