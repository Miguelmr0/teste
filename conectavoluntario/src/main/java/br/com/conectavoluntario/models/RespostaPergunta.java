
package br.com.conectavoluntario.models;

public class RespostaPergunta {

    private Long idResposta;
    private Long idPergunta;
    private Long idCandidatura;
    private String resposta;

    public RespostaPergunta() {
    }

    public RespostaPergunta(Long idResposta, Long idPergunta,
                            Long idCandidatura, String resposta) {

        this.idResposta = idResposta;
        this.idPergunta = idPergunta;
        this.idCandidatura = idCandidatura;
        this.resposta = resposta;
    }

    public Long getIdResposta() {
        return idResposta;
    }

    public void setIdResposta(Long idResposta) {
        this.idResposta = idResposta;
    }

    public Long getIdPergunta() {
        return idPergunta;
    }

    public void setIdPergunta(Long idPergunta) {
        this.idPergunta = idPergunta;
    }

    public Long getIdCandidatura() {
        return idCandidatura;
    }

    public void setIdCandidatura(Long idCandidatura) {
        this.idCandidatura = idCandidatura;
    }

    public String getResposta() {
        return resposta;
    }

    public void setResposta(String resposta) {
        this.resposta = resposta;
    }
}
