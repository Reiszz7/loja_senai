package br.com.senai.vendas.view;

import br.com.senai.vendas.dao.ClienteDAO;
import br.com.senai.vendas.dao.ProdutoDAO;
import br.com.senai.vendas.dao.VendaDAO;
import br.com.senai.vendas.model.Cliente;
import br.com.senai.vendas.model.FormaPagamento;
import br.com.senai.vendas.model.ItemCarrinho;
import br.com.senai.vendas.model.Produto;
import br.com.senai.vendas.model.Usuario;
import br.com.senai.vendas.model.VendaResumo;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class VendaPanel extends JPanel {

    private final Usuario usuario;
    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final ProdutoDAO produtoDAO = new ProdutoDAO();
    private final VendaDAO vendaDAO = new VendaDAO();
    private final JComboBox<Cliente> comboCliente = new JComboBox<>();
    private final JComboBox<Produto> comboProduto = new JComboBox<>();
    private final JSpinner campoQuantidade = new JSpinner(new SpinnerNumberModel(1, 1, 9999, 1));
    private final JComboBox<FormaPagamento> comboPagamento = new JComboBox<>(FormaPagamento.values());
    private final JLabel rotuloTotal = new JLabel("Total: R$ 0,00");
    private final List<ItemCarrinho> carrinho = new ArrayList<>();
    private final DefaultTableModel modeloCarrinho = new DefaultTableModel(
            new Object[]{"Produto", "Quantidade", "Preco unitario", "Subtotal"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabelaCarrinho = new JTable(modeloCarrinho);
    private final DefaultTableModel modeloHistorico = new DefaultTableModel(
            new Object[]{"Venda", "Data", "Cliente", "Pagamento", "Total"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public VendaPanel(Usuario usuario) {
        this.usuario = usuario;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        montarTela();
        atualizarDados();
    }

    private void montarTela() {
        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBorder(BorderFactory.createTitledBorder("Nova venda"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 5, 4, 5);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0;
        c.gridy = 0;
        formulario.add(new JLabel("Cliente:"), c);
        c.gridx = 1;
        c.gridwidth = 4;
        c.weightx = 1;
        formulario.add(comboCliente, c);
        c.gridwidth = 1;
        c.weightx = 0;

        c.gridx = 0;
        c.gridy = 1;
        formulario.add(new JLabel("Produto:"), c);
        c.gridx = 1;
        c.weightx = 1;
        formulario.add(comboProduto, c);
        c.gridx = 2;
        c.weightx = 0;
        formulario.add(new JLabel("Quantidade:"), c);
        c.gridx = 3;
        formulario.add(campoQuantidade, c);
        JButton botaoAdicionar = new JButton("Adicionar ao carrinho");
        botaoAdicionar.addActionListener(e -> adicionarAoCarrinho());
        c.gridx = 4;
        formulario.add(botaoAdicionar, c);

        c.gridx = 0;
        c.gridy = 2;
        formulario.add(new JLabel("Pagamento:"), c);
        c.gridx = 1;
        formulario.add(comboPagamento, c);

        rotuloTotal.setFont(rotuloTotal.getFont().deriveFont(Font.BOLD, 18f));
        c.gridx = 2;
        c.gridwidth = 2;
        formulario.add(rotuloTotal, c);
        c.gridwidth = 1;

        JButton botaoRemover = new JButton("Remover selecionado");
        botaoRemover.addActionListener(e -> removerItem());
        JButton botaoFinalizar = new JButton("Finalizar venda");
        botaoFinalizar.addActionListener(e -> finalizarVenda());
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botoes.add(botaoRemover);
        botoes.add(botaoFinalizar);
        c.gridx = 4;
        c.gridy = 2;
        formulario.add(botoes, c);

        JPanel painelCarrinho = new JPanel(new BorderLayout());
        painelCarrinho.setBorder(BorderFactory.createTitledBorder("Carrinho"));
        painelCarrinho.add(new JScrollPane(tabelaCarrinho), BorderLayout.CENTER);

        JPanel painelHistorico = new JPanel(new BorderLayout());
        painelHistorico.setBorder(BorderFactory.createTitledBorder("Ultimas vendas"));
        painelHistorico.add(new JScrollPane(new JTable(modeloHistorico)), BorderLayout.CENTER);

        JSplitPane divisao = new JSplitPane(JSplitPane.VERTICAL_SPLIT, painelCarrinho, painelHistorico);
        divisao.setResizeWeight(0.52);
        divisao.setBorder(null);

        add(formulario, BorderLayout.NORTH);
        add(divisao, BorderLayout.CENTER);
    }

    private void adicionarAoCarrinho() {
        Produto produto = (Produto) comboProduto.getSelectedItem();
        if (produto == null) {
            JOptionPane.showMessageDialog(this, "Cadastre um produto antes de vender.");
            return;
        }

        int quantidade = (Integer) campoQuantidade.getValue();
        ItemCarrinho itemExistente = procurarNoCarrinho(produto.getId());
        int quantidadeAtual = itemExistente == null ? 0 : itemExistente.getQuantidade();

        if (quantidadeAtual + quantidade > produto.getEstoque()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Estoque insuficiente. Disponivel: " + produto.getEstoque() + ".\n" +
                            "O produto nao pode ser vendido com estoque negativo."
            );
            return;
        }

        if (itemExistente == null) {
            carrinho.add(new ItemCarrinho(produto, quantidade));
        } else {
            itemExistente.adicionarQuantidade(quantidade);
        }
        campoQuantidade.setValue(1);
        atualizarCarrinho();
    }

    private ItemCarrinho procurarNoCarrinho(int produtoId) {
        for (ItemCarrinho item : carrinho) {
            if (item.getProduto().getId() == produtoId) {
                return item;
            }
        }
        return null;
    }

    private void removerItem() {
        int linha = tabelaCarrinho.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um item do carrinho.");
            return;
        }
        carrinho.remove(linha);
        atualizarCarrinho();
    }

    private void finalizarVenda() {
        Cliente cliente = (Cliente) comboCliente.getSelectedItem();
        FormaPagamento pagamento = (FormaPagamento) comboPagamento.getSelectedItem();

        if (cliente == null) {
            JOptionPane.showMessageDialog(this, "Cadastre e selecione um cliente.");
            return;
        }
        if (carrinho.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Adicione ao menos um produto ao carrinho.");
            return;
        }

        try {
            vendaDAO.finalizar(cliente, usuario, pagamento, carrinho);
            JOptionPane.showMessageDialog(this, "Venda finalizada e estoque atualizado.");
            carrinho.clear();
            atualizarCarrinho();
            atualizarDados();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Venda nao realizada", JOptionPane.ERROR_MESSAGE);
            atualizarDados();
        }
    }

    public void atualizarDados() {
        try {
            Cliente clienteSelecionado = (Cliente) comboCliente.getSelectedItem();
            Produto produtoSelecionado = (Produto) comboProduto.getSelectedItem();

            comboCliente.removeAllItems();
            for (Cliente cliente : clienteDAO.listar()) {
                comboCliente.addItem(cliente);
                if (clienteSelecionado != null && cliente.getId() == clienteSelecionado.getId()) {
                    comboCliente.setSelectedItem(cliente);
                }
            }

            comboProduto.removeAllItems();
            for (Produto produto : produtoDAO.listar()) {
                comboProduto.addItem(produto);
                if (produtoSelecionado != null && produto.getId() == produtoSelecionado.getId()) {
                    comboProduto.setSelectedItem(produto);
                }
            }

            carregarHistorico();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao atualizar vendas: " + e.getMessage());
        }
    }

    private void atualizarCarrinho() {
        modeloCarrinho.setRowCount(0);
        BigDecimal total = BigDecimal.ZERO;

        for (ItemCarrinho item : carrinho) {
            modeloCarrinho.addRow(new Object[]{
                    item.getProduto().getNome(),
                    item.getQuantidade(),
                    formatarDinheiro(item.getProduto().getPreco()),
                    formatarDinheiro(item.getSubtotal())
            });
            total = total.add(item.getSubtotal());
        }
        rotuloTotal.setText("Total: " + formatarDinheiro(total));
    }

    private void carregarHistorico() throws Exception {
        modeloHistorico.setRowCount(0);
        DateTimeFormatter formatoData = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        for (VendaResumo venda : vendaDAO.listarUltimas()) {
            String pagamento;
            try {
                pagamento = FormaPagamento.valueOf(venda.formaPagamento()).toString();
            } catch (IllegalArgumentException e) {
                pagamento = venda.formaPagamento();
            }
            modeloHistorico.addRow(new Object[]{
                    venda.id(), venda.data().format(formatoData), venda.cliente(),
                    pagamento, formatarDinheiro(venda.valorTotal())
            });
        }
    }

    private String formatarDinheiro(BigDecimal valor) {
        return "R$ " + valor.setScale(2, RoundingMode.HALF_UP).toPlainString().replace(".", ",");
    }
}
