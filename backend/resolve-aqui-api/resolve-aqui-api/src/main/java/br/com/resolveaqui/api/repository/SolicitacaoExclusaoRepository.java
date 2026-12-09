
package br.com.resolveaqui.api.repository;

import br.com.resolveaqui.api.model.SolicitacaoExclusao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SolicitacaoExclusaoRepository
        extends JpaRepository<SolicitacaoExclusao, Long> {

    List<SolicitacaoExclusao> findByUsuarioId(Long usuarioId);

    boolean existsByUsuarioIdAndStatus(Long usuarioId, String status);

    List<SolicitacaoExclusao> findAllByOrderByDataSolicitacaoDesc();
}