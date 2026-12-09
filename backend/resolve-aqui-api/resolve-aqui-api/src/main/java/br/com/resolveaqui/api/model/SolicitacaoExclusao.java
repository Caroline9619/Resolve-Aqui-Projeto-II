
package br.com.resolveaqui.api.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "solicitacoes_exclusao")
public class SolicitacaoExclusao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(length = 1000)
    private String motivo;

    @Column(nullable = false, length = 20)
    private String status = "PENDENTE";

    @Column(nullable = false)
    private LocalDateTime dataSolicitacao;

    public SolicitacaoExclusao() {
    }

    public SolicitacaoExclusao(Usuario usuario, String motivo) {
        this.usuario = usuario;
        this.motivo = motivo;
        this.status = "PENDENTE";
        this.dataSolicitacao = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public String getMotivo() {
        return motivo;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getDataSolicitacao() {
        return dataSolicitacao;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
