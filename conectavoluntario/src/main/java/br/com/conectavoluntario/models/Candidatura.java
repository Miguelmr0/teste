
package br.com.conectavoluntario.models;

import java.time.LocalDate;

public class Candidatura {

    private Long idCandidatura;
    private Long idVaga;
    private Long idVoluntario;
    private LocalDate dataCandidatura;
    private String statusCandidatura;

    public Candidatura() {
    }

    public Candidatura(Long idCandidatura, Long idVaga,
                       Long idVoluntario, LocalDate dataCandidatura,
                       String statusCandidatura) {

        this.idCandidatura = idCandidatura;
        this.idVaga = idVaga;
        this.idVoluntario = idVoluntario;
        this.dataCandidatura = dataCandidatura;
        this.statusCandidatura = statusCandidatura;
    }

    public Long getIdCandidatura() {
        return idCandidatura;
    }

    public void setIdCandidatura(Long idCandidatura) {
        this.idCandidatura = idCandidatura;
    }

    public Long getIdVaga() {
        return idVaga;
    }

    public void setIdVaga(Long idVaga) {
        this.idVaga = idVaga;
    }

    public Long getIdVoluntario() {
        return idVoluntario;
    }

    public void setIdVoluntario(Long idVoluntario) {
        this.idVoluntario = idVoluntario;
    }

    public LocalDate getDataCandidatura() {
        return dataCandidatura;
    }

    public void setDataCandidatura(LocalDate dataCandidatura) {
        this.dataCandidatura = dataCandidatura;
    }

    public String getStatusCandidatura() {
        return statusCandidatura;
    }

    public void setStatusCandidatura(String statusCandidatura) {
        this.statusCandidatura = statusCandidatura;
    }
}
