package br.com.resolveaqui.api.service;

import br.com.resolveaqui.api.dto.AtendimentoRequestDTO;
import br.com.resolveaqui.api.dto.AtendimentoResponseDTO;
import br.com.resolveaqui.api.model.Atendimento;
import br.com.resolveaqui.api.model.Ocorrencia;
import br.com.resolveaqui.api.repository.AtendimentoRepository;
import br.com.resolveaqui.api.repository.OcorrenciaRepository;
import br.com.resolveaqui.api.model.HistoricoOcorrencia;
import br.com.resolveaqui.api.repository.HistoricoOcorrenciaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import br.com.resolveaqui.api.enums.StatusOcorrencia;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AtendimentoService {

    private final AtendimentoRepository repository;
    private final OcorrenciaRepository ocorrenciaRepository;
    private final HistoricoOcorrenciaRepository historicoRepository;

    public AtendimentoService(
        AtendimentoRepository repository,
        OcorrenciaRepository ocorrenciaRepository,
        HistoricoOcorrenciaRepository historicoRepository) {

    this.repository = repository;
    this.ocorrenciaRepository = ocorrenciaRepository;
    this.historicoRepository = historicoRepository;
}

    @Transactional
    public AtendimentoResponseDTO cadastrar(
            AtendimentoRequestDTO dto) {

        Ocorrencia ocorrencia = ocorrenciaRepository
                .findById(dto.ocorrenciaId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Ocorrência não encontrada."
                ));

        Atendimento atendimento = new Atendimento(
                dto.descricao(),
                LocalDateTime.now(),
                ocorrencia
        );

        Atendimento atendimentoSalvo = repository.save(atendimento);

       ocorrencia.setStatus(StatusOcorrencia.EM_ATENDIMENTO);
ocorrenciaRepository.save(ocorrencia);

// Registra a movimentação no histórico
HistoricoOcorrencia historico = new HistoricoOcorrencia(
        ocorrencia,
        "Servidor",
        "Atendimento iniciado: " + dto.descricao(),
        "Em atendimento"
);

historicoRepository.save(historico);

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