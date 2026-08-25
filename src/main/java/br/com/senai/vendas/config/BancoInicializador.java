package br.com.senai.vendas.config;

import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Cria as tabelas na primeira execucao e inclui um usuario de demonstracao.
 * O mesmo SQL tambem esta disponivel na pasta database para a apresentacao.
 */
public final class BancoInicializador {

    private BancoInicializador() {
    }

    public static void inicializar() throws SQLException {
        try (Connection conexao = Conexao.abrir(); Statement comando = conexao.createStatement()) {
            comando.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS usuarios (
                        id INT AUTO_INCREMENT PRIMARY KEY,
                        nome_usuario VARCHAR(50) NOT NULL UNIQUE,
                        senha_hash VARCHAR(60) NOT NULL
                    )
                    """);

            comando.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS produtos (
                        id INT AUTO_INCREMENT PRIMARY KEY,
                        nome VARCHAR(100) NOT NULL,
                        descricao VARCHAR(255),
                        preco DECIMAL(10,2) NOT NULL,
                        estoque INT NOT NULL DEFAULT 0,
                        CONSTRAINT chk_produto_preco CHECK (preco >= 0),
                        CONSTRAINT chk_produto_estoque CHECK (estoque >= 0)
                    )
                    """);

            comando.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS clientes (
                        id INT AUTO_INCREMENT PRIMARY KEY,
                        nome VARCHAR(100) NOT NULL,
                        cpf VARCHAR(14) NOT NULL UNIQUE,
                        telefone VARCHAR(20),
                        email VARCHAR(100),
                        cep VARCHAR(9),
                        logradouro VARCHAR(120),
                        numero VARCHAR(10),
                        bairro VARCHAR(80),
                        cidade VARCHAR(80),
                        uf CHAR(2)
                    )
                    """);

            comando.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS vendas (
                        id INT AUTO_INCREMENT PRIMARY KEY,
                        cliente_id INT NOT NULL,
                        usuario_id INT NOT NULL,
                        data_venda DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        forma_pagamento VARCHAR(30) NOT NULL,
                        valor_total DECIMAL(10,2) NOT NULL,
                        FOREIGN KEY (cliente_id) REFERENCES clientes(id),
                        FOREIGN KEY (usuario_id) REFERENCES usuarios(id)
                    )
                    """);

            comando.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS itens_venda (
                        id INT AUTO_INCREMENT PRIMARY KEY,
                        venda_id INT NOT NULL,
                        produto_id INT NOT NULL,
                        quantidade INT NOT NULL,
                        preco_unitario DECIMAL(10,2) NOT NULL,
                        subtotal DECIMAL(10,2) NOT NULL,
                        CONSTRAINT chk_item_quantidade CHECK (quantidade > 0),
                        FOREIGN KEY (venda_id) REFERENCES vendas(id),
                        FOREIGN KEY (produto_id) REFERENCES produtos(id)
                    )
                    """);
        }

        criarUsuarioInicial();
    }

    private static void criarUsuarioInicial() throws SQLException {
        String consulta = "SELECT id FROM usuarios WHERE nome_usuario = ?";

        try (Connection conexao = Conexao.abrir();
             PreparedStatement comando = conexao.prepareStatement(consulta)) {
            comando.setString(1, "admin");

            try (ResultSet resultado = comando.executeQuery()) {
                if (resultado.next()) {
                    return;
                }
            }

            // BCrypt inclui um salt aleatorio; a senha original nunca vai para o banco.
            String hash = BCrypt.hashpw("admin12345678", BCrypt.gensalt(12));
            String insert = "INSERT INTO usuarios (nome_usuario, senha_hash) VALUES (?, ?)";

            try (PreparedStatement cadastro = conexao.prepareStatement(insert)) {
                cadastro.setString(1, "admin");
                cadastro.setString(2, hash);
                cadastro.executeUpdate();
            }
        }
    }
}
