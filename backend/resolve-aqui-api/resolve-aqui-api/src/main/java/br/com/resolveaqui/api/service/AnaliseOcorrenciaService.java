
package br.com.resolveaqui.api.service;

import br.com.resolveaqui.api.dto.AnaliseOcorrenciaRequestDTO;
import br.com.resolveaqui.api.dto.AnaliseOcorrenciaResponseDTO;
import br.com.resolveaqui.api.enums.StatusOcorrencia;
import br.com.resolveaqui.api.model.AnaliseOcorrencia;
import br.com.resolveaqui.api.model.HistoricoOcorrencia;
import br.com.resolveaqui.api.model.Ocorrencia;
import br.com.resolveaqui.api.repository.AnaliseOcorrenciaRepository;
import br.com.resolveaqui.api.repository.HistoricoOcorrenciaRepository;
import br.com.resolveaqui.api.repository.OcorrenciaRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AnaliseOcorrenciaService {

    private final AnaliseOcorrenciaRepository repository;
    private final OcorrenciaRepository ocorrenciaRepository;
    private final HistoricoOcorrenciaRepository historicoRepository;
    private final NotificacaoEmailService notificacaoEmailService;

   public AnaliseOcorrenciaService(
        AnaliseOcorrenciaRepository repository,
        OcorrenciaRepository ocorrenciaRepository,
        HistoricoOcorrenciaRepository historicoRepository,
        NotificacaoEmailService notificacaoEmailService) {

    this.repository = repository;
    this.ocorrenciaRepository = ocorrenciaRepository;
    this.historicoRepository = historicoRepository;
    this.notificacaoEmailService = notificacaoEmailService;
}

    @Transactional
    public AnaliseOcorrenciaResponseDTO cadastrar(
            AnaliseOcorrenciaRequestDTO dto) {

        Ocorrencia ocorrencia = ocorrenciaRepository
                .findById(dto.ocorrenciaId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Ocorrência não encontrada."
                ));

        // Procura uma análise anterior da ocorrência.
        // Se existir, atualiza. Se não existir, cria uma nova.
        AnaliseOcorrencia analise = repository
                .findByOcorrencia_Id(dto.ocorrenciaId())
                .orElseGet(() -> new AnaliseOcorrencia(
                        dto.resultado(),
                        dto.observacao(),
                        LocalDateTime.now(),
                        ocorrencia
                ));

        analise.setResultado(dto.resultado());
        analise.setObservacao(dto.observacao());
        analise.setDataAnalise(LocalDateTime.now());
        analise.setOcorrencia(ocorrencia);

        String decisao = dto.decisao();

        if (decisao != null && !decisao.isBlank()) {

            // Valida os campos obrigatórios do formulário do servidor.
            if (dto.solucaoServidor() == null
                    || dto.solucaoServidor().isBlank()) {
                throw new IllegalArgumentException(
                        "Informe a solução do servidor."
                );
            }

            if (dto.profissionalResponsavel() == null
                    || dto.profissionalResponsavel().isBlank()) {
                throw new IllegalArgumentException(
                        "Informe o profissional responsável."
                );
            }

            if (dto.prazoResolucao() == null) {
                throw new IllegalArgumentException(
                        "Informe o prazo de resolução."
                );
            }

            analise.setSolucaoServidor(dto.solucaoServidor());
            analise.setProfissionalResponsavel(
                    dto.profissionalResponsavel()
            );
            analise.setPrazoResolucao(dto.prazoResolucao());
            analise.setDecisao(decisao);

            String movimentacao;
            String statusHistorico;

            if ("RESOLVER".equalsIgnoreCase(decisao)) {

                ocorrencia.setStatus(StatusOcorrencia.EM_ATENDIMENTO);

                movimentacao =
                        "Servidor assumiu a resolução da ocorrência. "
                        + "Solução: " + dto.solucaoServidor()
                        + ". Profissional responsável: "
                        + dto.profissionalResponsavel()
                        + ". Prazo: " + dto.prazoResolucao();

                statusHistorico = "Em atendimento";

                analise.setJustificativaEncaminhamento(null);

            } else if ("ENCAMINHAR".equalsIgnoreCase(decisao)) {

                if (dto.justificativaEncaminhamento() == null
                        || dto.justificativaEncaminhamento().isBlank()) {
                    throw new IllegalArgumentException(
                            "Informe a justificativa para encaminhar "
                            + "à Gestão Municipal."
                    );
                }

                ocorrencia.setStatus(StatusOcorrencia.EM_ANALISE);

                analise.setJustificativaEncaminhamento(
                        dto.justificativaEncaminhamento()
                );

                movimentacao =
                        "Servidor solicitou decisão da Gestão Municipal. "
                        + "Solução proposta: " + dto.solucaoServidor()
                        + ". Profissional indicado: "
                        + dto.profissionalResponsavel()
                        + ". Prazo previsto: " + dto.prazoResolucao()
                        + ". Justificativa: "
                        + dto.justificativaEncaminhamento();

                statusHistorico = "Em análise";

            } else {
                throw new IllegalArgumentException(
                        "Decisão inválida. Selecione RESOLVER ou ENCAMINHAR."
                );
            }

            historicoRepository.save(new HistoricoOcorrencia(
                    ocorrencia,
                    "Servidor",
                    movimentacao,
                    statusHistorico
            ));

notificacaoEmailService.enviarEmail(
        ocorrencia.getUsuario().getEmail(),
        "Atualização da ocorrência - Resolve Aqui",
        "Olá, " + ocorrencia.getUsuario().getNome() + "!\n\n"
                + "Sua ocorrência recebeu uma atualização.\n"
                + "Protocolo: " + ocorrencia.getProtocolo() + "\n"
                + "Movimentação: " + movimentacao + "\n"
                + "Status: " + statusHistorico + "\n\n"
                + "Acompanhe sua ocorrência pelo sistema Resolve Aqui."
);


        } else {

            // Mantém o funcionamento do formulário antigo
            // utilizado pela Gestão Municipal.
            ocorrencia.setStatus(StatusOcorrencia.EM_ANALISE);

            historicoRepository.save(new HistoricoOcorrencia(
                    ocorrencia,
                    "Servidor",
                    "Análise realizada: " + dto.resultado(),
                    "Em análise"
            ));

            notificacaoEmailService.enviarEmail(
        ocorrencia.getUsuario().getEmail(),
        "Análise da ocorrência atualizada - Resolve Aqui",
        "Olá, " + ocorrencia.getUsuario().getNome() + "!\n\n"
                + "Sua ocorrência passou por uma análise.\n"
                + "Protocolo: " + ocorrencia.getProtocolo() + "\n"
                + "Resultado: " + dto.resultado() + "\n"
                + "Status: Em análise\n\n"
                + "Acompanhe sua ocorrência pelo sistema Resolve Aqui."
);
        }

        ocorrenciaRepository.save(ocorrencia);

        AnaliseOcorrencia analiseSalva = repository.save(analise);

        return AnaliseOcorrenciaResponseDTO.fromEntity(analiseSalva);
    }

    @Transactional(readOnly = true)
    public List<AnaliseOcorrenciaResponseDTO> listarTodos() {

        return repository.findAll()
                .stream()
                .map(AnaliseOcorrenciaResponseDTO::fromEntity)
                .toList();
    }
}
