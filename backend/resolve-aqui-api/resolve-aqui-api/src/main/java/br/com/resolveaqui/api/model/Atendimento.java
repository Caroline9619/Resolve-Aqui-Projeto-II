package br.com.resolveaqui.api.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "atendimentos")
public class Atendimento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 1000)
    private String descricao;

    @Column(nullable = false)
    private LocalDateTime dataAtendimento;

    @ManyToOne
    @JoinColumn(name = "ocorrencia_id", nullable = false)
    private Ocorrencia ocorrencia;

    //Novos campos para decisões da Gestão Municipal

    @Column(length = 50)
    private String tipoDecisao;

    @Column(length = 150)
    private String profissionalResponsavel;

    private LocalDate prazoResolucao;

    @Column(length = 50)
    private String registradoPor;

    public Atendimento() {

    }

    //Construtor mantido para preservar o atendimento do servidor

    public Atendimento(
        String descricao,
        LocalDateTime dataAtendimento,
        Ocorrencia ocorrencia) {
            
            this.descricao = descricao;
            this.dataAtendimento = dataAtendimento;
            this.ocorrencia = ocorrencia;
        }

        public Long getId() {
            return id;
        }

        public String getDescricao(){
            return descricao;
        }

        public void setDescricao(String descricao){
            this.descricao = descricao;
        }

        public LocalDateTime getDataAtendimento(){
            return dataAtendimento;
        }

        public void setDataAtendimento(LocalDateTime dataAtendimento){
            this.dataAtendimento = dataAtendimento;
        }

        public Ocorrencia getOcorrencia(){
            return ocorrencia;
        }

        public void setOcorrencia(Ocorrencia ocorrencia){
            this.ocorrencia = ocorrencia;
        }

        public String getTipoDecisao(){
            return tipoDecisao;
        }

        public void setTipoDecisao(String tipoDecisao){
            this.tipoDecisao = tipoDecisao;
        }

        public String getProfissionalResponsavel(){
            return profissionalResponsavel;
        }

        public void setProfissionalResponsavel(String profissionalResponsavel){
            this.profissionalResponsavel = profissionalResponsavel;
        }

        public LocalDate getPrazoResolucao(){
            return prazoResolucao;
        }

        public void setPrazoResolucao(LocalDate prazoResolucao){
            this.prazoResolucao = prazoResolucao;
        }

        public String getRegistradoPor(){
            return registradoPor;
        }

        public void setRegistradoPor(String registradoPor){
            this.registradoPor = registradoPor;
        }
}