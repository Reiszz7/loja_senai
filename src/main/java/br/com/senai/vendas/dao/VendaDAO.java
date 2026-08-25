package br.com.senai.vendas.dao;

import br.com.senai.vendas.config.Conexao;
import br.com.senai.vendas.model.Cliente;
import br.com.senai.vendas.model.FormaPagamento;
import br.com.senai.vendas.model.ItemCarrinho;
import br.com.senai.vendas.model.Usuario;
import br.com.senai.vendas.model.VendaResumo;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class VendaDAO {

    public void finalizar(Cliente cliente, Usuario usuario, FormaPagamento pagamento,
                          List<ItemCarrinho> itens) throws SQLException {
        if (itens.isEmpty()) {
            throw new IllegalArgumentException("Adicione pelo menos um produto ao carrinho.");
        }

        BigDecimal total = itens.stream()
                .map(ItemCarrinho::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        try (Connection conexao = Conexao.abrir()) {
            conexao.setAutoCommit(false);

            try {
                int vendaId = inserirVenda(conexao, cliente, usuario, pagamento, total);

                for (ItemCarrinho item : itens) {
                    // O WHERE garante no proprio banco que o estoque nunca fique negativo.
                    baixarEstoque(conexao, item);
                    inserirItem(conexao, vendaId, item);
                }

                conexao.commit();
            } catch (SQLException e) {
                conexao.rollback();
                throw e;
            } catch (RuntimeException e) {
                conexao.rollback();
                throw e;
            } finally {
                conexao.setAutoCommit(true);
            }
        }
    }

    public List<VendaResumo> listarUltimas() throws SQLException {
        List<VendaResumo> vendas = new ArrayList<>();
        String sql = """
                SELECT v.id, v.data_venda, c.nome AS cliente,
                       v.forma_pagamento, v.valor_total
                FROM vendas v
                INNER JOIN clientes c ON c.id = v.cliente_id
                ORDER BY v.id DESC
                LIMIT 50
                """;

        try (Connection conexao = Conexao.abrir();
             Statement comando = conexao.createStatement();
             ResultSet resultado = comando.executeQuery(sql)) {
            while (resultado.next()) {
                Timestamp data = resultado.getTimestamp("data_venda");
                vendas.add(new VendaResumo(
                        resultado.getInt("id"),
                        data.toLocalDateTime(),
                        resultado.getString("cliente"),
                        resultado.getString("forma_pagamento"),
                        resultado.getBigDecimal("valor_total")
                ));
            }
        }
        return vendas;
    }

    private int inserirVenda(Connection conexao, Cliente cliente, Usuario usuario,
                             FormaPagamento pagamento, BigDecimal total) throws SQLException {
        String sql = """
                INSERT INTO vendas (cliente_id, usuario_id, forma_pagamento, valor_total)
                VALUES (?, ?, ?, ?)
                """;

        try (PreparedStatement comando = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            comando.setInt(1, cliente.getId());
            comando.setInt(2, usuario.getId());
            comando.setString(3, pagamento.name());
            comando.setBigDecimal(4, total);
            comando.executeUpdate();

            try (ResultSet chaves = comando.getGeneratedKeys()) {
                if (chaves.next()) {
                    return chaves.getInt(1);
                }
                throw new SQLException("Nao foi possivel obter o numero da venda.");
            }
        }
    }

    private void baixarEstoque(Connection conexao, ItemCarrinho item) throws SQLException {
        String sql = """
                UPDATE produtos
                SET estoque = estoque - ?
                WHERE id = ? AND estoque >= ?
                """;

        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, item.getQuantidade());
            comando.setInt(2, item.getProduto().getId());
            comando.setInt(3, item.getQuantidade());

            if (comando.executeUpdate() == 0) {
                throw new SQLException(
                        "Estoque insuficiente para o produto: " + item.getProduto().getNome()
                );
            }
        }
    }

    private void inserirItem(Connection conexao, int vendaId, ItemCarrinho item) throws SQLException {
        String sql = """
                INSERT INTO itens_venda
                (venda_id, produto_id, quantidade, preco_unitario, subtotal)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, vendaId);
            comando.setInt(2, item.getProduto().getId());
            comando.setInt(3, item.getQuantidade());
            comando.setBigDecimal(4, item.getProduto().getPreco());
            comando.setBigDecimal(5, item.getSubtotal());
            comando.executeUpdate();
        }
    }
}
