
package br.com.resolveaqui.api.repository;

import br.com.resolveaqui.api.model.HistoricoOcorrencia;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HistoricoOcorrenciaRepository
        extends JpaRepository<HistoricoOcorrencia, Long> {

    List<HistoricoOcorrencia> findByOcorrenciaIdOrderByDataMovimentacaoAsc(
            Long ocorrenciaId
    );

}