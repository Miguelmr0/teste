
package br.com.conectavoluntario.models;

public class VoluntarioCategoria {

    private Long idVoluntario;
    private Long idCategoria;

    public VoluntarioCategoria() {
    }

    public VoluntarioCategoria(Long idVoluntario, Long idCategoria) {
        this.idVoluntario = idVoluntario;
        this.idCategoria = idCategoria;
    }

    public Long getIdVoluntario() {
        return idVoluntario;
    }

    public void setIdVoluntario(Long idVoluntario) {
        this.idVoluntario = idVoluntario;
    }

    public Long getIdCategoria() {
        return idCategoria;
    }

    public void setIdCategoria(Long idCategoria) {
        this.idCategoria = idCategoria;
    }
}
