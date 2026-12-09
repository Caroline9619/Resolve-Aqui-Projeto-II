package br.com.resolveaqui.api.dto;

public class PreferenciasAlertaDTO {

    private boolean alertaRegistrada;
    private boolean alertaAnalise;
    private boolean alertaEncaminhada;
    private boolean alertaAtendimento;
    private boolean alertaConcluida;
    private boolean alertaVencimento;
    private boolean alertaAtraso;

    public PreferenciasAlertaDTO() {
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