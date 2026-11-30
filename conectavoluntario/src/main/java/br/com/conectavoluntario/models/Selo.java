
package br.com.conectavoluntario.models;

public class Selo {

    private Long idSelo;
    private String nomeSelo;
    private String descricao;
    private double horasNecessarias;
    private String nivel;

    public Selo() {
    }

    public Selo(Long idSelo, String nomeSelo, String descricao,
                double horasNecessarias, String nivel) {

        this.idSelo = idSelo;
        this.nomeSelo = nomeSelo;
        this.descricao = descricao;
        this.horasNecessarias = horasNecessarias;
        this.nivel = nivel;
    }

    public Long getIdSelo() {
        return idSelo;
    }

    public void setIdSelo(Long idSelo) {
        this.idSelo = idSelo;
    }

    public String getNomeSelo() {
        return nomeSelo;
    }

    public void setNomeSelo(String nomeSelo) {
        this.nomeSelo = nomeSelo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public double getHorasNecessarias() {
        return horasNecessarias;
    }

    public void setHorasNecessarias(double horasNecessarias) {
        this.horasNecessarias = horasNecessarias;
    }

    public String getNivel() {
        return nivel;
    }

    public void setNivel(String nivel) {
        this.nivel = nivel;
    }
}
