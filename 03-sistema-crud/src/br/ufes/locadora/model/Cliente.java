package br.ufes.locadora.model;

import java.sql.Date;

public class Cliente {
    private int idCliente;
    private String nomeCliente;
    private String nuCpf;
    private String nuRg;
    private Date dtNascimento;
    private String nuTelefone;
    private String dsEmail;
    private String nuCnh;
    private String tpCategoriaCnh;
    private Date dtValidadeCnh;
    private Date dtPrimeiraHabilitacao;
    private String tpSituacao;
    private Endereco endereco;

    public Cliente() {}

    public int getIdCliente() { return idCliente; }
    public void setIdCliente(int idCliente) { this.idCliente = idCliente; }
    public String getNomeCliente() { return nomeCliente; }
    public void setNomeCliente(String nomeCliente) { this.nomeCliente = nomeCliente; }
    public String getNuCpf() { return nuCpf; }
    public void setNuCpf(String nuCpf) { this.nuCpf = nuCpf; }
    public String getNuRg() { return nuRg; }
    public void setNuRg(String nuRg) { this.nuRg = nuRg; }
    public Date getDtNascimento() { return dtNascimento; }
    public void setDtNascimento(Date dtNascimento) { this.dtNascimento = dtNascimento; }
    public String getNuTelefone() { return nuTelefone; }
    public void setNuTelefone(String nuTelefone) { this.nuTelefone = nuTelefone; }
    public String getDsEmail() { return dsEmail; }
    public void setDsEmail(String dsEmail) { this.dsEmail = dsEmail; }
    public String getNuCnh() { return nuCnh; }
    public void setNuCnh(String nuCnh) { this.nuCnh = nuCnh; }
    public String getTpCategoriaCnh() { return tpCategoriaCnh; }
    public void setTpCategoriaCnh(String tpCategoriaCnh) { this.tpCategoriaCnh = tpCategoriaCnh; }
    public Date getDtValidadeCnh() { return dtValidadeCnh; }
    public void setDtValidadeCnh(Date dtValidadeCnh) { this.dtValidadeCnh = dtValidadeCnh; }
    public Date getDtPrimeiraHabilitacao() { return dtPrimeiraHabilitacao; }
    public void setDtPrimeiraHabilitacao(Date dtPrimeiraHabilitacao) { this.dtPrimeiraHabilitacao = dtPrimeiraHabilitacao; }
    public String getTpSituacao() { return tpSituacao; }
    public void setTpSituacao(String tpSituacao) { this.tpSituacao = tpSituacao; }
    public Endereco getEndereco() { return endereco; }
    public void setEndereco(Endereco endereco) { this.endereco = endereco; }
}
