
package br.com.resolveaqui.api.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "historico_ocorrencias")
public class HistoricoOcorrencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ocorrencia_id", nullable = false)
    private Ocorrencia ocorrencia;

    @Column(nullable = false)
    private LocalDateTime dataMovimentacao;

    @Column(nullable = false, length = 50)
    private String perfil;

    @Column(nullable = false, length = 500)
    private String acaoRealizada;

    @Column(nullable = false, length = 30)
    private String statusFinal;

    public HistoricoOcorrencia() {
    }

    public HistoricoOcorrencia(
            Ocorrencia ocorrencia,
            String perfil,
            String acaoRealizada,
            String statusFinal) {

        this.ocorrencia = ocorrencia;
        this.perfil = perfil;
        this.acaoRealizada = acaoRealizada;
        this.statusFinal = statusFinal;
    }

    @PrePersist
    public void antesDeSalvar() {
        if (dataMovimentacao == null) {
            dataMovimentacao = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public Ocorrencia getOcorrencia() {
        return ocorrencia;
    }

    public void setOcorrencia(Ocorrencia ocorrencia) {
        this.ocorrencia = ocorrencia;
    }

    public LocalDateTime getDataMovimentacao() {
        return dataMovimentacao;
    }

    public String getPerfil() {
        return perfil;
    }

    public String getAcaoRealizada() {
        return acaoRealizada;
    }

    public String getStatusFinal() {
        return statusFinal;
    }
}