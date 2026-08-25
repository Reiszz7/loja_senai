package br.com.senai.vendas.view;

import br.com.senai.vendas.dao.ClienteDAO;
import br.com.senai.vendas.model.Cliente;
import br.com.senai.vendas.service.EnderecoViaCep;
import br.com.senai.vendas.service.ViaCepService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

public class ClientePanel extends JPanel {

    private final JTextField campoNome = new JTextField(18);
    private final JTextField campoCpf = new JTextField(14);
    private final JTextField campoTelefone = new JTextField(14);
    private final JTextField campoEmail = new JTextField(18);
    private final JTextField campoCep = new JTextField(9);
    private final JTextField campoLogradouro = new JTextField(20);
    private final JTextField campoNumero = new JTextField(8);
    private final JTextField campoBairro = new JTextField(16);
    private final JTextField campoCidade = new JTextField(16);
    private final JTextField campoUf = new JTextField(3);
    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final ViaCepService viaCepService = new ViaCepService();
    private final DefaultTableModel modeloTabela = new DefaultTableModel(
            new Object[]{"ID", "Nome", "CPF", "Telefone", "Cidade", "UF"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public ClientePanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        montarFormulario();
        add(new JScrollPane(new JTable(modeloTabela)), BorderLayout.CENTER);
        carregarTabela();
    }

    private void montarFormulario() {
        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBorder(BorderFactory.createTitledBorder("Cadastro de clientes"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 5, 3, 5);
        c.fill = GridBagConstraints.HORIZONTAL;

        adicionarCampo(formulario, c, 0, 0, "Nome:", campoNome);
        adicionarCampo(formulario, c, 0, 2, "CPF:", campoCpf);
        adicionarCampo(formulario, c, 1, 0, "Telefone:", campoTelefone);
        adicionarCampo(formulario, c, 1, 2, "E-mail:", campoEmail);

        c.gridx = 0;
        c.gridy = 2;
        c.weightx = 0;
        formulario.add(new JLabel("CEP:"), c);
        c.gridx = 1;
        c.weightx = 1;
        formulario.add(campoCep, c);
        JButton botaoCep = new JButton("Buscar na API ViaCEP");
        botaoCep.addActionListener(e -> buscarCep());
        c.gridx = 2;
        c.gridwidth = 2;
        c.weightx = 0;
        formulario.add(botaoCep, c);
        c.gridwidth = 1;

        adicionarCampo(formulario, c, 3, 0, "Rua:", campoLogradouro);
        adicionarCampo(formulario, c, 3, 2, "Numero:", campoNumero);
        adicionarCampo(formulario, c, 4, 0, "Bairro:", campoBairro);
        adicionarCampo(formulario, c, 4, 2, "Cidade:", campoCidade);
        adicionarCampo(formulario, c, 5, 0, "UF:", campoUf);

        JButton botaoSalvar = new JButton("Cadastrar cliente");
        botaoSalvar.addActionListener(e -> cadastrar());
        JButton botaoLimpar = new JButton("Limpar campos");
        botaoLimpar.addActionListener(e -> limpar());
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(botaoSalvar);
        botoes.add(botaoLimpar);

        c.gridx = 0;
        c.gridy = 6;
        c.gridwidth = 4;
        formulario.add(botoes, c);
        add(formulario, BorderLayout.NORTH);
    }

    private void adicionarCampo(JPanel painel, GridBagConstraints c, int linha, int coluna,
                                String rotulo, JTextField campo) {
        c.gridx = coluna;
        c.gridy = linha;
        c.gridwidth = 1;
        c.weightx = 0;
        painel.add(new JLabel(rotulo), c);
        c.gridx = coluna + 1;
        c.weightx = 1;
        painel.add(campo, c);
    }

    private void buscarCep() {
        setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
        try {
            EnderecoViaCep endereco = viaCepService.buscar(campoCep.getText());
            campoCep.setText(endereco.getCep());
            campoLogradouro.setText(endereco.getLogradouro());
            campoBairro.setText(endereco.getBairro());
            campoCidade.setText(endereco.getLocalidade());
            campoUf.setText(endereco.getUf());
            campoNumero.requestFocus();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Nao foi possivel buscar o CEP: " + e.getMessage());
        } finally {
            setCursor(java.awt.Cursor.getDefaultCursor());
        }
    }

    private void cadastrar() {
        String nome = campoNome.getText().trim();
        String cpf = campoCpf.getText().trim();
        if (nome.isBlank() || cpf.isBlank()) {
            JOptionPane.showMessageDialog(this, "Nome e CPF sao obrigatorios.");
            return;
        }

        Cliente cliente = new Cliente(
                nome, cpf, campoTelefone.getText().trim(), campoEmail.getText().trim(),
                campoCep.getText().trim(), campoLogradouro.getText().trim(),
                campoNumero.getText().trim(), campoBairro.getText().trim(),
                campoCidade.getText().trim(), campoUf.getText().trim().toUpperCase()
        );

        try {
            clienteDAO.cadastrar(cliente);
            JOptionPane.showMessageDialog(this, "Cliente cadastrado com sucesso.");
            limpar();
            carregarTabela();
        } catch (Exception e) {
            String mensagem = e.getMessage();
            if (mensagem != null && mensagem.toLowerCase().contains("duplicate")) {
                mensagem = "Ja existe um cliente com esse CPF.";
            }
            JOptionPane.showMessageDialog(this, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void carregarTabela() {
        try {
            List<Cliente> clientes = clienteDAO.listar();
            modeloTabela.setRowCount(0);
            for (Cliente cliente : clientes) {
                modeloTabela.addRow(new Object[]{
                        cliente.getId(), cliente.getNome(), cliente.getCpf(),
                        cliente.getTelefone(), cliente.getCidade(), cliente.getUf()
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao listar clientes: " + e.getMessage());
        }
    }

    private void limpar() {
        campoNome.setText("");
        campoCpf.setText("");
        campoTelefone.setText("");
        campoEmail.setText("");
        campoCep.setText("");
        campoLogradouro.setText("");
        campoNumero.setText("");
        campoBairro.setText("");
        campoCidade.setText("");
        campoUf.setText("");
        campoNome.requestFocus();
    }
}
