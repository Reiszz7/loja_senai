package br.com.senai.vendas.model;

public class Usuario {

    private final int id;
    private final String nomeUsuario;

    public Usuario(int id, String nomeUsuario) {
        this.id = id;
        this.nomeUsuario = nomeUsuario;
    }

    public int getId() {
        return id;
    }

    public String getNomeUsuario() {
        return nomeUsuario;
    }
}
