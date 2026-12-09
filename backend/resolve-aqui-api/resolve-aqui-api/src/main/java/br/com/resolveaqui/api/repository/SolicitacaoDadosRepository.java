
package br.com.resolveaqui.api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.resolveaqui.api.model.SolicitacaoDados;

public interface SolicitacaoDadosRepository
        extends JpaRepository<SolicitacaoDados, Long> {

    List<SolicitacaoDados> findByUsuarioId(Long usuarioId);

    List<SolicitacaoDados> findAllByOrderByDataSolicitacaoDesc();
}
