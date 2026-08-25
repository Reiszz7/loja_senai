package br.com.senai.vendas.view;

import br.com.senai.vendas.dao.ProdutoDAO;
import br.com.senai.vendas.model.Produto;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ProdutoPanel extends JPanel {

    private final JTextField campoNome = new JTextField(18);
    private final JTextField campoDescricao = new JTextField(22);
    private final JTextField campoPreco = new JTextField(10);
    private final JSpinner campoEstoque = new JSpinner(new SpinnerNumberModel(0, 0, 999999, 1));
    private final DefaultTableModel modeloTabela = new DefaultTableModel(
            new Object[]{"ID", "Nome", "Descricao", "Preco", "Estoque"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modeloTabela);
    private final ProdutoDAO produtoDAO = new ProdutoDAO();
    private List<Produto> produtos = new ArrayList<>();

    public ProdutoPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        montarFormulario();
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        tabela.getSelectionModel().addListSelectionListener(e -> preencherSelecionado());
        carregarTabela();
    }

    private void montarFormulario() {
        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBorder(BorderFactory.createTitledBorder("Cadastro de produtos"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 5, 4, 5);
        c.fill = GridBagConstraints.HORIZONTAL;

        adicionarCampo(formulario, c, 0, "Nome:", campoNome);
        adicionarCampo(formulario, c, 1, "Descricao:", campoDescricao);
        adicionarCampo(formulario, c, 2, "Preco (ex.: 19,90):", campoPreco);
        adicionarCampo(formulario, c, 3, "Estoque:", campoEstoque);

        JButton botaoCadastrar = new JButton("Cadastrar novo");
        botaoCadastrar.addActionListener(e -> cadastrar());
        JButton botaoAtualizar = new JButton("Atualizar selecionado");
        botaoAtualizar.addActionListener(e -> atualizar());
        JButton botaoLimpar = new JButton("Limpar campos");
        botaoLimpar.addActionListener(e -> limpar());

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(botaoCadastrar);
        botoes.add(botaoAtualizar);
        botoes.add(botaoLimpar);
        c.gridx = 0;
        c.gridy = 4;
        c.gridwidth = 2;
        formulario.add(botoes, c);
        add(formulario, BorderLayout.NORTH);
    }

    private void adicionarCampo(JPanel painel, GridBagConstraints c, int linha,
                                String rotulo, java.awt.Component campo) {
        c.gridx = 0;
        c.gridy = linha;
        c.gridwidth = 1;
        c.weightx = 0;
        painel.add(new JLabel(rotulo), c);
        c.gridx = 1;
        c.weightx = 1;
        painel.add(campo, c);
    }

    private Produto lerFormulario(int id) {
        String nome = campoNome.getText().trim();
        if (nome.isBlank()) {
            throw new IllegalArgumentException("Informe o nome do produto.");
        }

        String textoPreco = campoPreco.getText().trim().replace(",", ".");
        BigDecimal preco;
        try {
            preco = new BigDecimal(textoPreco);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Informe um preco valido, como 19,90.");
        }

        return new Produto(
                id,
                nome,
                campoDescricao.getText().trim(),
                preco,
                (Integer) campoEstoque.getValue()
        );
    }

    private void cadastrar() {
        try {
            produtoDAO.cadastrar(lerFormulario(0));
            JOptionPane.showMessageDialog(this, "Produto cadastrado com sucesso.");
            limpar();
            carregarTabela();
        } catch (Exception e) {
            mostrarErro(e);
        }
    }

    private void atualizar() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um produto na tabela.");
            return;
        }

        try {
            produtoDAO.atualizar(lerFormulario(produtos.get(linha).getId()));
            JOptionPane.showMessageDialog(this, "Produto atualizado com sucesso.");
            limpar();
            carregarTabela();
        } catch (Exception e) {
            mostrarErro(e);
        }
    }

    public void carregarTabela() {
        try {
            produtos = produtoDAO.listar();
            modeloTabela.setRowCount(0);
            for (Produto produto : produtos) {
                modeloTabela.addRow(new Object[]{
                        produto.getId(), produto.getNome(), produto.getDescricao(),
                        "R$ " + produto.getPreco().setScale(2), produto.getEstoque()
                });
            }
        } catch (Exception e) {
            mostrarErro(e);
        }
    }

    private void preencherSelecionado() {
        int linha = tabela.getSelectedRow();
        if (linha >= 0 && linha < produtos.size()) {
            Produto produto = produtos.get(linha);
            campoNome.setText(produto.getNome());
            campoDescricao.setText(produto.getDescricao());
            campoPreco.setText(produto.getPreco().toPlainString().replace(".", ","));
            campoEstoque.setValue(produto.getEstoque());
        }
    }

    private void limpar() {
        tabela.clearSelection();
        campoNome.setText("");
        campoDescricao.setText("");
        campoPreco.setText("");
        campoEstoque.setValue(0);
        campoNome.requestFocus();
    }

    private void mostrarErro(Exception e) {
        JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
    }
}
