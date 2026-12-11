package br.com.resolveaqui.api.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.resolveaqui.api.dto.SolicitacaoDadosResponseDTO;
import br.com.resolveaqui.api.model.SolicitacaoDados;
import br.com.resolveaqui.api.model.Usuario;
import br.com.resolveaqui.api.repository.SolicitacaoDadosRepository;

@Service
public class SolicitacaoDadosService {

    private final SolicitacaoDadosRepository repository;

    public SolicitacaoDadosService(
            SolicitacaoDadosRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public SolicitacaoDadosResponseDTO solicitarAcesso(Usuario usuario) {

        if (usuario == null || usuario.getId() == null) {
            throw new IllegalArgumentException(
                    "Usuário não autenticado."
            );
        }

        SolicitacaoDados solicitacao =
                new SolicitacaoDados(usuario, "ACESSO_DADOS");

        SolicitacaoDados salva = repository.save(solicitacao);

        return SolicitacaoDadosResponseDTO.fromEntity(salva);
    }

    @Transactional(readOnly = true)
    public List<SolicitacaoDadosResponseDTO> listarTodas() {

        return repository.findAllByOrderByDataSolicitacaoDesc()
                .stream()
                .map(SolicitacaoDadosResponseDTO::fromEntity)
                .toList();
    }


    @Transactional(readOnly = true)
    public List<SolicitacaoDadosResponseDTO> listarMinhasSolicitacoes(
            Usuario usuario) {

        if (usuario == null || usuario.getId() == null) {
            throw new IllegalArgumentException(
                    "Usuário não autenticado.");
        }

        return repository.findByUsuarioId(usuario.getId())
                .stream()
                .map(SolicitacaoDadosResponseDTO::fromEntity)
                .toList();
    }

    @Transactional
    public SolicitacaoDadosResponseDTO analisarSolicitacao(
            Long id,
            String decisao) {

        SolicitacaoDados solicitacao = repository.findById(id)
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

        SolicitacaoDados salva = repository.save(solicitacao);

        return SolicitacaoDadosResponseDTO.fromEntity(salva);
    }
}