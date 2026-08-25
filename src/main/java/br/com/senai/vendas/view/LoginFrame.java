package br.com.senai.vendas.view;

import br.com.senai.vendas.dao.UsuarioDAO;
import br.com.senai.vendas.model.Usuario;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

public class LoginFrame extends JFrame {

    private final JTextField campoUsuario = new JTextField(20);
    private final JPasswordField campoSenha = new JPasswordField(20);
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    public LoginFrame() {
        setTitle("Sistema de Vendas - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(440, 310);
        setLocationRelativeTo(null);
        montarTela();
    }

    private void montarTela() {
        JPanel titulo = new JPanel(new BorderLayout());
        titulo.setBorder(BorderFactory.createEmptyBorder(22, 25, 8, 25));
        JLabel textoTitulo = new JLabel("Sistema de Vendas SENAI", JLabel.CENTER);
        textoTitulo.setFont(textoTitulo.getFont().deriveFont(Font.BOLD, 22f));
        titulo.add(textoTitulo, BorderLayout.CENTER);

        JPanel formulario = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(7, 7, 7, 7);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0;
        c.gridy = 0;
        formulario.add(new JLabel("Usuario:"), c);
        c.gridx = 1;
        formulario.add(campoUsuario, c);

        c.gridx = 0;
        c.gridy = 1;
        formulario.add(new JLabel("Senha:"), c);
        c.gridx = 1;
        formulario.add(campoSenha, c);

        JButton botaoEntrar = new JButton("Entrar");
        botaoEntrar.addActionListener(e -> entrar());
        JButton botaoCadastrar = new JButton("Cadastrar usuario");
        botaoCadastrar.addActionListener(e -> new CadastroUsuarioDialog(this).setVisible(true));

        JPanel botoes = new JPanel();
        botoes.setBorder(BorderFactory.createEmptyBorder(5, 5, 20, 5));
        botoes.add(botaoEntrar);
        botoes.add(botaoCadastrar);

        getRootPane().setDefaultButton(botaoEntrar);
        add(titulo, BorderLayout.NORTH);
        add(formulario, BorderLayout.CENTER);
        add(botoes, BorderLayout.SOUTH);
    }

    private void entrar() {
        String usuarioDigitado = campoUsuario.getText().trim();
        String senhaDigitada = new String(campoSenha.getPassword());

        if (usuarioDigitado.isBlank() || senhaDigitada.isBlank()) {
            JOptionPane.showMessageDialog(this, "Informe usuario e senha.");
            return;
        }

        try {
            Usuario usuario = usuarioDAO.autenticar(usuarioDigitado, senhaDigitada);
            if (usuario == null) {
                JOptionPane.showMessageDialog(this, "Usuario ou senha incorretos.");
                campoSenha.setText("");
                return;
            }

            new PrincipalFrame(usuario).setVisible(true);
            dispose();
        } catch (Exception e) {
            mostrarErro(e);
        }
    }

    private void mostrarErro(Exception e) {
        JOptionPane.showMessageDialog(
                this,
                "Erro ao acessar o banco: " + e.getMessage(),
                "Erro",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
