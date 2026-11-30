
package br.com.conectavoluntario.models;

import java.time.LocalDate;

public class Vaga {
    private String categoria;

    private Long idVaga;
    private Long idInstituicao;
    private Long idCategoria;
    private String tituloVaga;
    private String local;
    private String descricao;
    private String habilidadesRequeridas;
    private int vagasLimite;
    private LocalDate dataEvento;
    private String status;

    public Vaga() {
    }

    public Vaga(Long idVaga, Long idInstituicao, Long idCategoria,
                String tituloVaga, String local, String descricao,
                String habilidadesRequeridas, int vagasLimite,
                LocalDate dataEvento, String status) {

        this.idVaga = idVaga;
        this.idInstituicao = idInstituicao;
        this.idCategoria = idCategoria;
        this.tituloVaga = tituloVaga;
        this.local = local;
        this.descricao = descricao;
        this.habilidadesRequeridas = habilidadesRequeridas;
        this.vagasLimite = vagasLimite;
        this.dataEvento = dataEvento;
        this.status = status;
    }

    public Long getIdVaga() {
        return idVaga;
    }

    public void setIdVaga(Long idVaga) {
        this.idVaga = idVaga;
    }

    public Long getIdInstituicao() {
        return idInstituicao;
    }

    public void setIdInstituicao(Long idInstituicao) {
        this.idInstituicao = idInstituicao;
    }

    public Long getIdCategoria() {
        return idCategoria;
    }

    public void setIdCategoria(Long idCategoria) {
        this.idCategoria = idCategoria;
    }

    public String getTituloVaga() {
        return tituloVaga;
    }

    public void setTituloVaga(String tituloVaga) {
        this.tituloVaga = tituloVaga;
    }

    public String getLocal() {
        return local;
    }

    public void setLocal(String local) {
        this.local = local;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getHabilidadesRequeridas() {
        return habilidadesRequeridas;
    }

    public void setHabilidadesRequeridas(String habilidadesRequeridas) {
        this.habilidadesRequeridas = habilidadesRequeridas;
    }

    public int getVagasLimite() {
        return vagasLimite;
    }

    public void setVagasLimite(int vagasLimite) {
        this.vagasLimite = vagasLimite;
    }

    public LocalDate getDataEvento() {
        return dataEvento;
    }

    public void setDataEvento(LocalDate dataEvento) {
        this.dataEvento = dataEvento;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
}
