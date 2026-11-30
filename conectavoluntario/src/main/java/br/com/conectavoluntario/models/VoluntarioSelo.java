
package br.com.conectavoluntario.models;

public class VoluntarioSelo {

    private Long idVoluntario;
    private Long idSelo;

    public VoluntarioSelo() {
    }

    public VoluntarioSelo(Long idVoluntario, Long idSelo) {
        this.idVoluntario = idVoluntario;
        this.idSelo = idSelo;
    }

    public Long getIdVoluntario() {
        return idVoluntario;
    }

    public void setIdVoluntario(Long idVoluntario) {
        this.idVoluntario = idVoluntario;
    }

    public Long getIdSelo() {
        return idSelo;
    }

    public void setIdSelo(Long idSelo) {
        this.idSelo = idSelo;
    }
}
