package com.mercado360.model;

public class Banca extends EntidadeBase {

    private String nome;
    private String numero;
    private String setor;

    public Banca() {
        super();
    }

    public Banca(Long id, String nome, String numero, String setor) {
        super(id);
        this.nome = nome;
        this.numero = numero;
        this.setor = setor;
    }

    public Banca(String nome, String numero, String setor) {
        super();
        this.nome = nome;
        this.numero = numero;
        this.setor = setor;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public String getSetor() {
        return setor;
    }

    public void setSetor(String setor) {
        this.setor = setor;
    }

    @Override
    public String toString() {
        if (numero != null && !numero.isBlank()) {
            return nome + " (" + numero + ")";
        }
        return nome != null ? nome : "";
    }
}