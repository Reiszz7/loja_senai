package br.com.senai.vendas.dao;

import br.com.senai.vendas.config.Conexao;
import br.com.senai.vendas.model.Produto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ProdutoDAO {

    public void cadastrar(Produto produto) throws SQLException {
        validar(produto);
        String sql = "INSERT INTO produtos (nome, descricao, preco, estoque) VALUES (?, ?, ?, ?)";

        try (Connection conexao = Conexao.abrir();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            preencherComando(comando, produto);
            comando.executeUpdate();
        }
    }

    public void atualizar(Produto produto) throws SQLException {
        validar(produto);
        String sql = "UPDATE produtos SET nome = ?, descricao = ?, preco = ?, estoque = ? WHERE id = ?";

        try (Connection conexao = Conexao.abrir();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            preencherComando(comando, produto);
            comando.setInt(5, produto.getId());
            comando.executeUpdate();
        }
    }

    public List<Produto> listar() throws SQLException {
        List<Produto> produtos = new ArrayList<>();
        String sql = "SELECT id, nome, descricao, preco, estoque FROM produtos ORDER BY nome";

        try (Connection conexao = Conexao.abrir();
             Statement comando = conexao.createStatement();
             ResultSet resultado = comando.executeQuery(sql)) {
            while (resultado.next()) {
                produtos.add(new Produto(
                        resultado.getInt("id"),
                        resultado.getString("nome"),
                        resultado.getString("descricao"),
                        resultado.getBigDecimal("preco"),
                        resultado.getInt("estoque")
                ));
            }
        }
        return produtos;
    }

    private void preencherComando(PreparedStatement comando, Produto produto) throws SQLException {
        comando.setString(1, produto.getNome());
        comando.setString(2, produto.getDescricao());
        comando.setBigDecimal(3, produto.getPreco());
        comando.setInt(4, produto.getEstoque());
    }

    private void validar(Produto produto) {
        if (produto.getEstoque() < 0) {
            throw new IllegalArgumentException("O estoque nao pode ser negativo.");
        }
        if (produto.getPreco().signum() < 0) {
            throw new IllegalArgumentException("O preco nao pode ser negativo.");
        }
    }
}
