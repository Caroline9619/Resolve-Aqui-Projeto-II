package br.com.resolveaqui.api.repository;

import br.com.resolveaqui.api.model.PreferenciasAlerta;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PreferenciasAlertaRepository
        extends JpaRepository<PreferenciasAlerta, Long> {

    Optional<PreferenciasAlerta> findByUsuarioId(Long usuarioId);
}