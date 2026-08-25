package br.com.senai.vendas.model;

import java.math.BigDecimal;

public class Produto {

    private int id;
    private String nome;
    private String descricao;
    private BigDecimal preco;
    private int estoque;

    public Produto(int id, String nome, String descricao, BigDecimal preco, int estoque) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.preco = preco;
        this.estoque = estoque;
    }

    public Produto(String nome, String descricao, BigDecimal preco, int estoque) {
        this(0, nome, descricao, preco, estoque);
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public int getEstoque() {
        return estoque;
    }

    @Override
    public String toString() {
        return nome + " (estoque: " + estoque + ")";
    }
}
