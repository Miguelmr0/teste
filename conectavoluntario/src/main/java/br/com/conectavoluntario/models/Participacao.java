
package br.com.conectavoluntario.models;

import java.time.LocalDate;

public class Participacao {

    private Long idParticipacao;
    private Long idCandidatura;
    private double horasCumpridas;
    private String statusParticipacao;
    private LocalDate dataConfirmacao;

    public Participacao() {
    }

    public Participacao(Long idParticipacao, Long idCandidatura,
                        double horasCumpridas, String statusParticipacao,
                        LocalDate dataConfirmacao) {

        this.idParticipacao = idParticipacao;
        this.idCandidatura = idCandidatura;
        this.horasCumpridas = horasCumpridas;
        this.statusParticipacao = statusParticipacao;
        this.dataConfirmacao = dataConfirmacao;
    }

    public Long getIdParticipacao() {
        return idParticipacao;
    }

    public void setIdParticipacao(Long idParticipacao) {
        this.idParticipacao = idParticipacao;
    }

    public Long getIdCandidatura() {
        return idCandidatura;
    }

    public void setIdCandidatura(Long idCandidatura) {
        this.idCandidatura = idCandidatura;
    }

    public double getHorasCumpridas() {
        return horasCumpridas;
    }

    public void setHorasCumpridas(double horasCumpridas) {
        this.horasCumpridas = horasCumpridas;
    }

    public String getStatusParticipacao() {
        return statusParticipacao;
    }

    public void setStatusParticipacao(String statusParticipacao) {
        this.statusParticipacao = statusParticipacao;
    }

    public LocalDate getDataConfirmacao() {
        return dataConfirmacao;
    }

    public void setDataConfirmacao(LocalDate dataConfirmacao) {
        this.dataConfirmacao = dataConfirmacao;
    }
}
