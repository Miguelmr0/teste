
package br.com.conectavoluntario.models;

public class Instituicao {
    private String cidade;
    private String responsavel;

    private Long idInstituicao;
    private String razaoSocial;
    private String cnpj;
    private String email;
    private String senha;
    private String telefone;
    private String causaPrincipal;
    private String descricao;

    public Instituicao() {
    }

    public Instituicao(Long idInstituicao, String razaoSocial,
                       String cnpj, String email, String senha,
                       String telefone, String causaPrincipal,
                       String descricao) {

        this.idInstituicao = idInstituicao;
        this.razaoSocial = razaoSocial;
        this.cnpj = cnpj;
        this.email = email;
        this.senha = senha;
        this.telefone = telefone;
        this.causaPrincipal = causaPrincipal;
        this.descricao = descricao;
    }

    public Long getIdInstituicao() {
        return idInstituicao;
    }

    public void setIdInstituicao(Long idInstituicao) {
        this.idInstituicao = idInstituicao;
    }

    public String getRazaoSocial() {
        return razaoSocial;
    }

    public void setRazaoSocial(String razaoSocial) {
        this.razaoSocial = razaoSocial;
    }

    public String getCnpj() {
        return cnpj;
    }

    public void setCnpj(String cnpj) {
        this.cnpj = cnpj;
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

    public String getCausaPrincipal() {
        return causaPrincipal;
    }

    public void setCausaPrincipal(String causaPrincipal) {
        this.causaPrincipal = causaPrincipal;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }
    public String getCidade() { return cidade; }
    public void setCidade(String cidade) { this.cidade = cidade; }
    public String getResponsavel() { return responsavel; }
    public void setResponsavel(String responsavel) { this.responsavel = responsavel; }
}
