
package br.com.conectavoluntario.models;

public class Recomendacao {

    private Long idRecomendacao;
    private Long idVoluntario;
    private Long idVaga;

    public Recomendacao() {
    }

    public Recomendacao(Long idRecomendacao, Long idVoluntario,
                        Long idVaga) {

        this.idRecomendacao = idRecomendacao;
        this.idVoluntario = idVoluntario;
        this.idVaga = idVaga;
    }

    public Long getIdRecomendacao() {
        return idRecomendacao;
    }

    public void setIdRecomendacao(Long idRecomendacao) {
        this.idRecomendacao = idRecomendacao;
    }

    public Long getIdVoluntario() {
        return idVoluntario;
    }

    public void setIdVoluntario(Long idVoluntario) {
        this.idVoluntario = idVoluntario;
    }

    public Long getIdVaga() {
        return idVaga;
    }

    public void setIdVaga(Long idVaga) {
        this.idVaga = idVaga;
    }
}
