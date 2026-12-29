package br.com.resolveaqui.api.service;

import br.com.resolveaqui.api.dto.EncaminhamentoRequestDTO;
import br.com.resolveaqui.api.dto.EncaminhamentoResponseDTO;
import br.com.resolveaqui.api.model.Encaminhamento;
import br.com.resolveaqui.api.model.Ocorrencia;
import br.com.resolveaqui.api.model.Orgao;
import br.com.resolveaqui.api.repository.EncaminhamentoRepository;
import br.com.resolveaqui.api.repository.OcorrenciaRepository;
import br.com.resolveaqui.api.repository.OrgaoRepository;
import br.com.resolveaqui.api.model.HistoricoOcorrencia;
import br.com.resolveaqui.api.repository.HistoricoOcorrenciaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import br.com.resolveaqui.api.enums.StatusOcorrencia;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EncaminhamentoService {

    private final EncaminhamentoRepository repository;
    private final OcorrenciaRepository ocorrenciaRepository;
    private final OrgaoRepository orgaoRepository;
    private final HistoricoOcorrenciaRepository historicoRepository;
    private final NotificacaoEmailService notificacaoEmailService;

   public EncaminhamentoService(
        EncaminhamentoRepository repository,
        OcorrenciaRepository ocorrenciaRepository,
        OrgaoRepository orgaoRepository,
        HistoricoOcorrenciaRepository historicoRepository,
        NotificacaoEmailService notificacaoEmailService) {

    this.repository = repository;
    this.ocorrenciaRepository = ocorrenciaRepository;
    this.orgaoRepository = orgaoRepository;
    this.historicoRepository = historicoRepository;
    this.notificacaoEmailService = notificacaoEmailService;
}
    @Transactional
    public EncaminhamentoResponseDTO cadastrar(
            EncaminhamentoRequestDTO dto) {

        Ocorrencia ocorrencia = ocorrenciaRepository
                .findById(dto.ocorrenciaId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Ocorrência não encontrada."
                ));

        Orgao orgao = orgaoRepository
                .findById(dto.orgaoId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Órgão não encontrado."
                ));

        Encaminhamento encaminhamento = new Encaminhamento(
                dto.observacao(),
                LocalDateTime.now(),
                ocorrencia,
                orgao
        );

        Encaminhamento encaminhamentoSalvo =
                repository.save(encaminhamento);

        ocorrencia.setStatus(StatusOcorrencia.ENCAMINHADA);
ocorrenciaRepository.save(ocorrencia);

// Registra a movimentação no histórico
HistoricoOcorrencia historico = new HistoricoOcorrencia(
        ocorrencia,
        "Gestão Municipal",
        "Ocorrência encaminhada para o órgão: " + orgao.getNome()
                + ". Justificativa: " + dto.observacao(),
        "Encaminhada"
);

historicoRepository.save(historico);
notificacaoEmailService.enviarEmail(
        ocorrencia.getUsuario().getEmail(),
        "Ocorrência encaminhada - Resolve Aqui",
        "Olá, " + ocorrencia.getUsuario().getNome() + "!\n\n"
                + "Sua ocorrência foi encaminhada para um órgão responsável.\n"
                + "Protocolo: " + ocorrencia.getProtocolo() + "\n"
                + "Órgão: " + orgao.getNome() + "\n"
                + "Justificativa: " + dto.observacao() + "\n"
                + "Status: Encaminhada\n\n"
                + "Acompanhe sua ocorrência pelo sistema Resolve Aqui."
);
        return EncaminhamentoResponseDTO.fromEntity(
                encaminhamentoSalvo
        );
    }

    @Transactional(readOnly = true)
    public List<EncaminhamentoResponseDTO> listarTodos() {

        return repository.findAll()
                .stream()
                .map(EncaminhamentoResponseDTO::fromEntity)
                .toList();
    }
}