package br.ufes.locadora.model;

public class Endereco {
    private int idEndereco;
    private String dsLogradouro;
    private String nuLogradouro;
    private String dsComplemento;
    private String nomeBairro;
    private String nomeCidade;
    private String sgUf;
    private String nuCep;

    public Endereco() {}

    public Endereco(String dsLogradouro, String nuLogradouro, String dsComplemento,
                    String nomeBairro, String nomeCidade, String sgUf, String nuCep) {
        this.dsLogradouro = dsLogradouro;
        this.nuLogradouro = nuLogradouro;
        this.dsComplemento = dsComplemento;
        this.nomeBairro = nomeBairro;
        this.nomeCidade = nomeCidade;
        this.sgUf = sgUf;
        this.nuCep = nuCep;
    }

    public int getIdEndereco() { return idEndereco; }
    public void setIdEndereco(int idEndereco) { this.idEndereco = idEndereco; }
    public String getDsLogradouro() { return dsLogradouro; }
    public void setDsLogradouro(String dsLogradouro) { this.dsLogradouro = dsLogradouro; }
    public String getNuLogradouro() { return nuLogradouro; }
    public void setNuLogradouro(String nuLogradouro) { this.nuLogradouro = nuLogradouro; }
    public String getDsComplemento() { return dsComplemento; }
    public void setDsComplemento(String dsComplemento) { this.dsComplemento = dsComplemento; }
    public String getNomeBairro() { return nomeBairro; }
    public void setNomeBairro(String nomeBairro) { this.nomeBairro = nomeBairro; }
    public String getNomeCidade() { return nomeCidade; }
    public void setNomeCidade(String nomeCidade) { this.nomeCidade = nomeCidade; }
    public String getSgUf() { return sgUf; }
    public void setSgUf(String sgUf) { this.sgUf = sgUf; }
    public String getNuCep() { return nuCep; }
    public void setNuCep(String nuCep) { this.nuCep = nuCep; }
}
