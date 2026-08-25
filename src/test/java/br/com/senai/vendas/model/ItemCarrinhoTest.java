package br.com.senai.vendas.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ItemCarrinhoTest {

    @Test
    void deveCalcularSubtotal() {
        Produto produto = new Produto(1, "Caderno", "", new BigDecimal("12.50"), 10);
        ItemCarrinho item = new ItemCarrinho(produto, 3);

        assertEquals(new BigDecimal("37.50"), item.getSubtotal());
    }

    @Test
    void deveSomarQuantidadeDoMesmoProduto() {
        Produto produto = new Produto(1, "Caneta", "", new BigDecimal("2.00"), 10);
        ItemCarrinho item = new ItemCarrinho(produto, 2);

        item.adicionarQuantidade(3);

        assertEquals(5, item.getQuantidade());
    }
}
