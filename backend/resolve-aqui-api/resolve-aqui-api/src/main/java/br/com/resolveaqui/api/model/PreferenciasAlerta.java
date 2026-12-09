
package br.com.resolveaqui.api.model;

import jakarta.persistence.*;

@Entity
@Table(name = "preferencias_alertas")
public class PreferenciasAlerta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "usuario_id", nullable = false, unique = true)
    private Usuario usuario;

    private boolean alertaRegistrada = true;

    private boolean alertaAnalise = true;

    private boolean alertaEncaminhada = true;

    private boolean alertaAtendimento = true;

    private boolean alertaConcluida = true;

    private boolean alertaVencimento = true;

    private boolean alertaAtraso = true;

    public PreferenciasAlerta() {
    }

    public PreferenciasAlerta(Usuario usuario) {
        this.usuario = usuario;
    }

    public Long getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public boolean isAlertaRegistrada() {
        return alertaRegistrada;
    }

    public void setAlertaRegistrada(boolean alertaRegistrada) {
        this.alertaRegistrada = alertaRegistrada;
    }

    public boolean isAlertaAnalise() {
        return alertaAnalise;
    }

    public void setAlertaAnalise(boolean alertaAnalise) {
        this.alertaAnalise = alertaAnalise;
    }

    public boolean isAlertaEncaminhada() {
        return alertaEncaminhada;
    }

    public void setAlertaEncaminhada(boolean alertaEncaminhada) {
        this.alertaEncaminhada = alertaEncaminhada;
    }

    public boolean isAlertaAtendimento() {
        return alertaAtendimento;
    }

    public void setAlertaAtendimento(boolean alertaAtendimento) {
        this.alertaAtendimento = alertaAtendimento;
    }

    public boolean isAlertaConcluida() {
        return alertaConcluida;
    }

    public void setAlertaConcluida(boolean alertaConcluida) {
        this.alertaConcluida = alertaConcluida;
    }

    public boolean isAlertaVencimento() {
        return alertaVencimento;
    }

    public void setAlertaVencimento(boolean alertaVencimento) {
        this.alertaVencimento = alertaVencimento;
    }

    public boolean isAlertaAtraso() {
        return alertaAtraso;
    }

    public void setAlertaAtraso(boolean alertaAtraso) {
        this.alertaAtraso = alertaAtraso;
    }
}
