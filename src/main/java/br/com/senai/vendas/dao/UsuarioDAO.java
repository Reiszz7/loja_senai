package br.com.senai.vendas.dao;

import br.com.senai.vendas.config.Conexao;
import br.com.senai.vendas.model.Usuario;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UsuarioDAO {

    public Usuario autenticar(String nomeUsuario, String senha) throws SQLException {
        String sql = "SELECT id, nome_usuario, senha_hash FROM usuarios WHERE nome_usuario = ?";

        try (Connection conexao = Conexao.abrir();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, nomeUsuario);

            try (ResultSet resultado = comando.executeQuery()) {
                if (resultado.next() && BCrypt.checkpw(senha, resultado.getString("senha_hash"))) {
                    return new Usuario(
                            resultado.getInt("id"),
                            resultado.getString("nome_usuario")
                    );
                }
            }
        }
        return null;
    }

    public void cadastrar(String nomeUsuario, String senha) throws SQLException {
        if (senha == null || senha.length() < 13) {
            throw new IllegalArgumentException("A senha deve ter no minimo 13 caracteres.");
        }

        String sql = "INSERT INTO usuarios (nome_usuario, senha_hash) VALUES (?, ?)";
        String hash = BCrypt.hashpw(senha, BCrypt.gensalt(12));

        try (Connection conexao = Conexao.abrir();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, nomeUsuario);
            comando.setString(2, hash);
            comando.executeUpdate();
        }
    }
}
