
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

    public SolicitacaoExclusaoService(
            SolicitacaoExclusaoRepository repository) {
        this.repository = repository;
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

        return repository.save(solicitacao);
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

        return SolicitacaoExclusaoResponseDTO.fromEntity(salva);
    }
}
