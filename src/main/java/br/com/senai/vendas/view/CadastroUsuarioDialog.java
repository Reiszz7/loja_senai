package br.com.senai.vendas.view;

import br.com.senai.vendas.dao.UsuarioDAO;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.SQLIntegrityConstraintViolationException;

public class CadastroUsuarioDialog extends JDialog {

    private final JTextField campoUsuario = new JTextField();
    private final JPasswordField campoSenha = new JPasswordField();
    private final JPasswordField campoConfirmacao = new JPasswordField();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    public CadastroUsuarioDialog(JFrame dono) {
        super(dono, "Cadastrar usuario", true);
        setSize(430, 270);
        setLocationRelativeTo(dono);
        montarTela();
    }

    private void montarTela() {
        JPanel formulario = new JPanel(new GridLayout(0, 1, 5, 5));
        formulario.setBorder(BorderFactory.createEmptyBorder(18, 25, 10, 25));
        formulario.add(new JLabel("Nome do usuario:"));
        formulario.add(campoUsuario);
        formulario.add(new JLabel("Senha (minimo de 13 caracteres):"));
        formulario.add(campoSenha);
        formulario.add(new JLabel("Confirme a senha:"));
        formulario.add(campoConfirmacao);

        JButton botaoSalvar = new JButton("Salvar usuario");
        botaoSalvar.addActionListener(e -> salvar());
        JPanel rodape = new JPanel();
        rodape.add(botaoSalvar);

        getRootPane().setDefaultButton(botaoSalvar);
        add(formulario, BorderLayout.CENTER);
        add(rodape, BorderLayout.SOUTH);
    }

    private void salvar() {
        String nome = campoUsuario.getText().trim();
        String senha = new String(campoSenha.getPassword());
        String confirmacao = new String(campoConfirmacao.getPassword());

        if (nome.isBlank()) {
            JOptionPane.showMessageDialog(this, "Informe o nome do usuario.");
            return;
        }
        if (senha.length() < 13) {
            JOptionPane.showMessageDialog(this, "A senha deve ter no minimo 13 caracteres.");
            return;
        }
        if (!senha.equals(confirmacao)) {
            JOptionPane.showMessageDialog(this, "As senhas nao sao iguais.");
            return;
        }

        try {
            usuarioDAO.cadastrar(nome, senha);
            JOptionPane.showMessageDialog(this, "Usuario cadastrado com sucesso.");
            dispose();
        } catch (SQLIntegrityConstraintViolationException e) {
            JOptionPane.showMessageDialog(this, "Esse nome de usuario ja existe.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao cadastrar: " + e.getMessage());
        }
    }
}
