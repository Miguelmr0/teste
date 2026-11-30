
package br.com.conectavoluntario.models;

public class RequisitoVaga {

    private Long idRequisito;
    private Long idVaga;
    private String descricao;

    public RequisitoVaga() {
    }

    public RequisitoVaga(Long idRequisito, Long idVaga,
                         String descricao) {

        this.idRequisito = idRequisito;
        this.idVaga = idVaga;
        this.descricao = descricao;
    }

    public Long getIdRequisito() {
        return idRequisito;
    }

    public void setIdRequisito(Long idRequisito) {
        this.idRequisito = idRequisito;
    }

    public Long getIdVaga() {
        return idVaga;
    }

    public void setIdVaga(Long idVaga) {
        this.idVaga = idVaga;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }
}
