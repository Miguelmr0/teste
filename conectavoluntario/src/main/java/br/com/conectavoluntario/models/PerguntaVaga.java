
package br.com.conectavoluntario.models;

public class PerguntaVaga {

    private Long idPergunta;
    private Long idVaga;
    private String pergunta;

    public PerguntaVaga() {
    }

    public PerguntaVaga(Long idPergunta, Long idVaga,
                        String pergunta) {

        this.idPergunta = idPergunta;
        this.idVaga = idVaga;
        this.pergunta = pergunta;
    }

    public Long getIdPergunta() {
        return idPergunta;
    }

    public void setIdPergunta(Long idPergunta) {
        this.idPergunta = idPergunta;
    }

    public Long getIdVaga() {
        return idVaga;
    }

    public void setIdVaga(Long idVaga) {
        this.idVaga = idVaga;
    }

    public String getPergunta() {
        return pergunta;
    }

    public void setPergunta(String pergunta) {
        this.pergunta = pergunta;
    }
}
