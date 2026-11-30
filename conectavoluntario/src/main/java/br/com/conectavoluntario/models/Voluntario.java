
package br.com.conectavoluntario.models;

import java.time.LocalDate;

public class Voluntario {

    private Long idVoluntario;
    private String cpf;
    private LocalDate dataNascimento;
    private String nome;
    private String email;
    private String senha;
    private String telefone;
    private String cidade;
    private String habilidades;
    private String disponibilidade;

    // Construtor vazio
    public Voluntario() {
    }

    // Construtor completo
    public Voluntario(Long idVoluntario, String cpf,
                      LocalDate dataNascimento, String nome,
                      String email, String senha, String telefone,
                      String cidade, String habilidades,
                      String disponibilidade) {

        this.idVoluntario = idVoluntario;
        this.cpf = cpf;
        this.dataNascimento = dataNascimento;
        this.nome = nome;
        this.email = email;
        this.senha = senha;
        this.telefone = telefone;
        this.cidade = cidade;
        this.habilidades = habilidades;
        this.disponibilidade = disponibilidade;
    }

    public Long getIdVoluntario() {
        return idVoluntario;
    }

    public void setIdVoluntario(Long idVoluntario) {
        this.idVoluntario = idVoluntario;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getCidade() {
        return cidade;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    public String getHabilidades() {
        return habilidades;
    }

    public void setHabilidades(String habilidades) {
        this.habilidades = habilidades;
    }

    public String getDisponibilidade() {
        return disponibilidade;
    }

    public void setDisponibilidade(String disponibilidade) {
        this.disponibilidade = disponibilidade;
    }
}
