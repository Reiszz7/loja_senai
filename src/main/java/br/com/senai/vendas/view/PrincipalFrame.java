package br.com.senai.vendas.view;

import br.com.senai.vendas.model.Usuario;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;

public class PrincipalFrame extends JFrame {

    public PrincipalFrame(Usuario usuario) {
        setTitle("Sistema de Vendas Online");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1050, 700);
        setMinimumSize(new java.awt.Dimension(900, 600));
        setLocationRelativeTo(null);
        montarTela(usuario);
    }

    private void montarTela(Usuario usuario) {
        ProdutoPanel produtoPanel = new ProdutoPanel();
        ClientePanel clientePanel = new ClientePanel();
        VendaPanel vendaPanel = new VendaPanel(usuario);

        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Produtos", produtoPanel);
        abas.addTab("Clientes / ViaCEP", clientePanel);
        abas.addTab("Vendas e pagamentos", vendaPanel);

        // Ao trocar de aba, os combos e as tabelas recebem os cadastros mais recentes.
        abas.addChangeListener(e -> {
            if (abas.getSelectedComponent() == produtoPanel) {
                produtoPanel.carregarTabela();
            } else if (abas.getSelectedComponent() == clientePanel) {
                clientePanel.carregarTabela();
            } else if (abas.getSelectedComponent() == vendaPanel) {
                vendaPanel.atualizarDados();
            }
        });

        JPanel rodape = new JPanel(new BorderLayout());
        rodape.add(new JLabel("  Usuario conectado: " + usuario.getNomeUsuario()), BorderLayout.WEST);

        add(abas, BorderLayout.CENTER);
        add(rodape, BorderLayout.SOUTH);
    }
}
