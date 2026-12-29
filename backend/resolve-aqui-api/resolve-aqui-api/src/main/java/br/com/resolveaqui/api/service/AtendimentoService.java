package br.com.resolveaqui.api.service;

import br.com.resolveaqui.api.dto.AtendimentoRequestDTO;
import br.com.resolveaqui.api.dto.AtendimentoResponseDTO;
import br.com.resolveaqui.api.enums.StatusOcorrencia;
import br.com.resolveaqui.api.model.Atendimento;
import br.com.resolveaqui.api.model.HistoricoOcorrencia;
import br.com.resolveaqui.api.model.Ocorrencia;
import br.com.resolveaqui.api.repository.AtendimentoRepository;
import br.com.resolveaqui.api.repository.HistoricoOcorrenciaRepository;
import br.com.resolveaqui.api.repository.OcorrenciaRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AtendimentoService {

    private final AtendimentoRepository repository;
    private final OcorrenciaRepository ocorrenciaRepository;
    private final HistoricoOcorrenciaRepository historicoRepository;
    private final NotificacaoEmailService notificacaoEmailService;

    public AtendimentoService(
        AtendimentoRepository repository,
        OcorrenciaRepository ocorrenciaRepository,
        HistoricoOcorrenciaRepository historicoRepository,
        NotificacaoEmailService notificacaoEmailService) {

    this.repository = repository;
    this.ocorrenciaRepository = ocorrenciaRepository;
    this.historicoRepository = historicoRepository;
    this.notificacaoEmailService = notificacaoEmailService;
}
    @Transactional
    public AtendimentoResponseDTO cadastrar(
            AtendimentoRequestDTO dto) {

        Ocorrencia ocorrencia = ocorrenciaRepository
                .findById(dto.ocorrenciaId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Ocorrência não encontrada."
                ));

        boolean decisaoGestao = "Gestão Municipal".equalsIgnoreCase(
                dto.registradoPor() == null ? "" : dto.registradoPor().trim()
        );

        if (decisaoGestao) {

            if (dto.tipoDecisao() == null || dto.tipoDecisao().isBlank()) {
                throw new IllegalArgumentException(
                        "Informe o tipo de decisão da Gestão Municipal."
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
        }

        Atendimento atendimento = new Atendimento(
                dto.descricao(),
                LocalDateTime.now(),
                ocorrencia
        );

        atendimento.setTipoDecisao(dto.tipoDecisao());
        atendimento.setProfissionalResponsavel(dto.profissionalResponsavel());
        atendimento.setPrazoResolucao(dto.prazoResolucao());

        String registradoPor = decisaoGestao
                ? "Gestão Municipal"
                : "Servidor";

        atendimento.setRegistradoPor(registradoPor);

        ocorrencia.setStatus(StatusOcorrencia.EM_ATENDIMENTO);
        ocorrenciaRepository.save(ocorrencia);

        String movimentacao;

        if (decisaoGestao) {

            movimentacao = "Decisão da Gestão Municipal: "
                    + dto.tipoDecisao()
                    + ". Providência: " + dto.descricao()
                    + ". Profissional responsável: "
                    + dto.profissionalResponsavel()
                    + ". Prazo de resolução: "
                    + dto.prazoResolucao();

        } else {

            movimentacao = "Atendimento iniciado: " + dto.descricao();
        }

        HistoricoOcorrencia historico = new HistoricoOcorrencia(
                ocorrencia,
                registradoPor,
                movimentacao,
                "Em atendimento"
        );

      historicoRepository.save(historico);

notificacaoEmailService.enviarEmail(
        ocorrencia.getUsuario().getEmail(),
        "Atendimento iniciado - Resolve Aqui",
        "Olá, " + ocorrencia.getUsuario().getNome() + "!\n\n"
                + "Sua ocorrência entrou em atendimento.\n"
                + "Protocolo: " + ocorrencia.getProtocolo() + "\n"
                + "Movimentação: " + movimentacao + "\n"
                + "Status: Em atendimento\n\n"
                + "Acompanhe sua ocorrência pelo sistema Resolve Aqui."
);

Atendimento atendimentoSalvo = repository.save(atendimento);

        return AtendimentoResponseDTO.fromEntity(atendimentoSalvo);
    }

    @Transactional(readOnly = true)
    public List<AtendimentoResponseDTO> listarTodos() {

        return repository.findAll()
                .stream()
                .map(AtendimentoResponseDTO::fromEntity)
                .toList();
    }
}