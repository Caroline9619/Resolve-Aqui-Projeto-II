
package br.com.resolveaqui.api.service;

import br.com.resolveaqui.api.dto.HistoricoOcorrenciaResponseDTO;
import br.com.resolveaqui.api.model.HistoricoOcorrencia;
import br.com.resolveaqui.api.model.Ocorrencia;
import br.com.resolveaqui.api.model.Usuario;
import br.com.resolveaqui.api.repository.HistoricoOcorrenciaRepository;
import br.com.resolveaqui.api.repository.OcorrenciaRepository;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class HistoricoOcorrenciaService {

    private final HistoricoOcorrenciaRepository historicoRepository;
    private final OcorrenciaRepository ocorrenciaRepository;

    public HistoricoOcorrenciaService(
            HistoricoOcorrenciaRepository historicoRepository,
            OcorrenciaRepository ocorrenciaRepository) {

        this.historicoRepository = historicoRepository;
        this.ocorrenciaRepository = ocorrenciaRepository;
    }

    @Transactional(readOnly = true)
    public List<HistoricoOcorrenciaResponseDTO> consultarPorProtocolo(
            String protocolo) {

        // Recupera o cidadão autenticado
        Authentication autenticacao =
                SecurityContextHolder.getContext().getAuthentication();

        if (autenticacao == null
                || !autenticacao.isAuthenticated()
                || !(autenticacao.getPrincipal() instanceof Usuario)) {

            throw new IllegalArgumentException(
                    "Usuário não autenticado."
            );
        }

        Usuario usuario = (Usuario) autenticacao.getPrincipal();

        // Localiza a ocorrência pelo protocolo
        Ocorrencia ocorrencia = ocorrenciaRepository
                .findByProtocolo(protocolo)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Ocorrência não encontrada."
                ));

        // Verifica se a ocorrência pertence ao cidadão autenticado
        if (!ocorrencia.getUsuario().getId().equals(usuario.getId())) {
            throw new IllegalArgumentException(
                    "Você não tem permissão para consultar esta ocorrência."
            );
        }

        // Busca as movimentações em ordem cronológica
        List<HistoricoOcorrencia> historicos =
                historicoRepository
                        .findByOcorrenciaIdOrderByDataMovimentacaoAsc(
                                ocorrencia.getId()
                        );

        return historicos.stream()
                .map(HistoricoOcorrenciaResponseDTO::fromEntity)
                .toList();
    }
}
