package br.com.senai.vendas.dao;

import br.com.senai.vendas.config.Conexao;
import br.com.senai.vendas.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {

    public void cadastrar(Cliente cliente) throws SQLException {
        String sql = """
                INSERT INTO clientes
                (nome, cpf, telefone, email, cep, logradouro, numero, bairro, cidade, uf)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conexao = Conexao.abrir();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, cliente.getNome());
            comando.setString(2, cliente.getCpf());
            comando.setString(3, cliente.getTelefone());
            comando.setString(4, cliente.getEmail());
            comando.setString(5, cliente.getCep());
            comando.setString(6, cliente.getLogradouro());
            comando.setString(7, cliente.getNumero());
            comando.setString(8, cliente.getBairro());
            comando.setString(9, cliente.getCidade());
            comando.setString(10, cliente.getUf());
            comando.executeUpdate();
        }
    }

    public List<Cliente> listar() throws SQLException {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT * FROM clientes ORDER BY nome";

        try (Connection conexao = Conexao.abrir();
             Statement comando = conexao.createStatement();
             ResultSet resultado = comando.executeQuery(sql)) {
            while (resultado.next()) {
                clientes.add(new Cliente(
                        resultado.getInt("id"),
                        resultado.getString("nome"),
                        resultado.getString("cpf"),
                        resultado.getString("telefone"),
                        resultado.getString("email"),
                        resultado.getString("cep"),
                        resultado.getString("logradouro"),
                        resultado.getString("numero"),
                        resultado.getString("bairro"),
                        resultado.getString("cidade"),
                        resultado.getString("uf")
                ));
            }
        }
        return clientes;
    }
}
