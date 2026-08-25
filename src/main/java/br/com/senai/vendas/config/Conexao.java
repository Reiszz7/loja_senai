package br.com.senai.vendas.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Centraliza a abertura de conexoes com o MySQL. */
public final class Conexao {

    private static final Properties PROPRIEDADES = carregarPropriedades();

    private Conexao() {
    }

    public static Connection abrir() throws SQLException {
        return DriverManager.getConnection(
                PROPRIEDADES.getProperty("db.url"),
                PROPRIEDADES.getProperty("db.usuario"),
                PROPRIEDADES.getProperty("db.senha")
        );
    }

    private static Properties carregarPropriedades() {
        Properties propriedades = new Properties();

        try (InputStream arquivo = Conexao.class.getResourceAsStream("/db.properties")) {
            if (arquivo == null) {
                throw new IllegalStateException("Arquivo db.properties nao encontrado.");
            }
            propriedades.load(arquivo);
            return propriedades;
        } catch (IOException e) {
            throw new IllegalStateException("Erro ao ler db.properties.", e);
        }
    }
}
