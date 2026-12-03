package br.com.resolveaqui.api.service;

import br.com.resolveaqui.api.dto.ConclusaoOcorrenciaRequestDTO;
import br.com.resolveaqui.api.dto.ConclusaoOcorrenciaResponseDTO;
import br.com.resolveaqui.api.model.ConclusaoOcorrencia;
import br.com.resolveaqui.api.model.Ocorrencia;
import br.com.resolveaqui.api.repository.ConclusaoOcorrenciaRepository;
import br.com.resolveaqui.api.repository.OcorrenciaRepository;
import br.com.resolveaqui.api.model.HistoricoOcorrencia;
import br.com.resolveaqui.api.repository.HistoricoOcorrenciaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import br.com.resolveaqui.api.enums.StatusOcorrencia;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ConclusaoOcorrenciaService {

    private final ConclusaoOcorrenciaRepository repository;
    private final OcorrenciaRepository ocorrenciaRepository;
    private final HistoricoOcorrenciaRepository historicoRepository;

    public ConclusaoOcorrenciaService(
        ConclusaoOcorrenciaRepository repository,
        OcorrenciaRepository ocorrenciaRepository,
        HistoricoOcorrenciaRepository historicoRepository) {

    this.repository = repository;
    this.ocorrenciaRepository = ocorrenciaRepository;
    this.historicoRepository = historicoRepository;
}

    @Transactional
    public ConclusaoOcorrenciaResponseDTO cadastrar(
            ConclusaoOcorrenciaRequestDTO dto) {

        Ocorrencia ocorrencia = ocorrenciaRepository
                .findById(dto.ocorrenciaId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Ocorrência não encontrada."
                ));

                if (repository.existsByOcorrencia_Id(dto.ocorrenciaId())) {
    throw new IllegalArgumentException(
            "Esta ocorrência já foi concluída."
    );
}

        ConclusaoOcorrencia conclusao = new ConclusaoOcorrencia(
                dto.resultado(),
                LocalDateTime.now(),
                ocorrencia
        );

        ConclusaoOcorrencia conclusaoSalva =
                repository.save(conclusao);

        ocorrencia.setStatus(StatusOcorrencia.CONCLUIDA);
ocorrenciaRepository.save(ocorrencia);

// Registra a movimentação no histórico
HistoricoOcorrencia historico = new HistoricoOcorrencia(
        ocorrencia,
        dto.concluidoPor(),
        "Ocorrência concluída: " + dto.resultado(),
        "Concluída"
);

historicoRepository.save(historico);

        return ConclusaoOcorrenciaResponseDTO.fromEntity(
                conclusaoSalva
        );
    }

    @Transactional(readOnly = true)
    public List<ConclusaoOcorrenciaResponseDTO> listarTodos() {

        return repository.findAll()
                .stream()
                .map(ConclusaoOcorrenciaResponseDTO::fromEntity)
                .toList();
    }
}
