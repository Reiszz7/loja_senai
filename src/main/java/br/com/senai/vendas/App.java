package br.com.senai.vendas;

import br.com.senai.vendas.config.BancoInicializador;
import br.com.senai.vendas.view.LoginFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Ponto de entrada do sistema de vendas. */
public class App {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                BancoInicializador.inicializar();
                new LoginFrame().setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(
                        null,
                        "Nao foi possivel iniciar o sistema.\n\n" +
                                "Confira se o MySQL esta ligado e revise o arquivo db.properties.\n\n" +
                                "Detalhe: " + e.getMessage(),
                        "Erro ao iniciar",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}
