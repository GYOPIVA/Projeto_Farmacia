package view;

import dao.ProdutoDAO;
import model.Produto;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class TelaAdmin extends JFrame {
    private final ProdutoDAO produtoDAO = new ProdutoDAO();

    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"ID", "Nome", "Fabricante", "Preço", "Estoque"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modelo);

    private final JTextField txtBusca = new JTextField(20);
    private final JTextField txtNome = new JTextField(14);
    private final JTextField txtFabricante = new JTextField(12);
    private final JTextField txtPreco = new JTextField(7);
    private final JTextField txtEstoque = new JTextField(5);

    private int idSelecionado = 0;

    public TelaAdmin() {
        setTitle("Farmácia - Administrador");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(850, 520);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        // Topo: busca
        JPanel painelBusca = new JPanel(new FlowLayout(FlowLayout.LEFT));
        painelBusca.add(new JLabel("Buscar:"));
        painelBusca.add(txtBusca);
        JButton btnBuscar = new JButton("Buscar");
        btnBuscar.addActionListener(e -> carregarTabela());
        painelBusca.add(btnBuscar);
        add(painelBusca, BorderLayout.NORTH);

        // Centro: tabela
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) preencherFormulario();
        });
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        // Baixo: formulário e botões
        JPanel painelCampos = new JPanel(new FlowLayout(FlowLayout.LEFT));
        painelCampos.add(new JLabel("Nome:"));
        painelCampos.add(txtNome);
        painelCampos.add(new JLabel("Fabricante:"));
        painelCampos.add(txtFabricante);
        painelCampos.add(new JLabel("Preço:"));
        painelCampos.add(txtPreco);
        painelCampos.add(new JLabel("Estoque:"));
        painelCampos.add(txtEstoque);

        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAdicionar = new JButton("Adicionar");
        JButton btnAtualizar = new JButton("Atualizar");
        JButton btnRemover = new JButton("Remover");
        JButton btnLimpar = new JButton("Limpar");
        btnAdicionar.addActionListener(e -> adicionar());
        btnAtualizar.addActionListener(e -> atualizar());
        btnRemover.addActionListener(e -> remover());
        btnLimpar.addActionListener(e -> limparFormulario());
        painelBotoes.add(btnAdicionar);
        painelBotoes.add(btnAtualizar);
        painelBotoes.add(btnRemover);
        painelBotoes.add(btnLimpar);
        JButton btnRelatorio = new JButton("Relatório de vendas");
        btnRelatorio.addActionListener(e -> new TelaRelatorioVendas().setVisible(true));
        painelBotoes.add(btnRelatorio);

        JPanel painelSul = new JPanel(new GridLayout(2, 1));
        painelSul.add(painelCampos);
        painelSul.add(painelBotoes);
        add(painelSul, BorderLayout.SOUTH);

        carregarTabela();
    }

    private void carregarTabela() {
        try {
            modelo.setRowCount(0);
            List<Produto> lista = produtoDAO.listar(txtBusca.getText().trim());
            for (Produto p : lista) {
                modelo.addRow(new Object[]{
                        p.getId(), p.getNome(), p.getFabricante(), p.getPreco(), p.getEstoque()
                });
            }
        } catch (SQLException ex) {
            erro(ex);
        }
    }

    private void preencherFormulario() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) return;
        idSelecionado = (int) modelo.getValueAt(linha, 0);
        txtNome.setText(String.valueOf(modelo.getValueAt(linha, 1)));
        Object fab = modelo.getValueAt(linha, 2);
        txtFabricante.setText(fab == null ? "" : fab.toString());
        txtPreco.setText(String.valueOf(modelo.getValueAt(linha, 3)));
        txtEstoque.setText(String.valueOf(modelo.getValueAt(linha, 4)));
    }

    private Produto lerFormulario() {
        String nome = txtNome.getText().trim();
        if (nome.isEmpty()) {
            throw new IllegalArgumentException("Informe o nome do produto.");
        }
        Produto p = new Produto();
        p.setId(idSelecionado);
        p.setNome(nome);
        p.setFabricante(txtFabricante.getText().trim());
        try {
            p.setPreco(Double.parseDouble(txtPreco.getText().trim().replace(",", ".")));
            p.setEstoque(Integer.parseInt(txtEstoque.getText().trim()));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Preço e estoque devem ser números válidos.");
        }
        if (p.getPreco() < 0 || p.getEstoque() < 0) {
            throw new IllegalArgumentException("Preço e estoque não podem ser negativos.");
        }
        return p;
    }

    private void adicionar() {
        try {
            produtoDAO.inserir(lerFormulario());
            limparFormulario();
            carregarTabela();
        } catch (IllegalArgumentException ex) {
            aviso(ex.getMessage());
        } catch (SQLException ex) {
            erro(ex);
        }
    }

    private void atualizar() {
        if (idSelecionado == 0) {
            aviso("Selecione um produto na tabela.");
            return;
        }
        try {
            produtoDAO.atualizar(lerFormulario());
            limparFormulario();
            carregarTabela();
        } catch (IllegalArgumentException ex) {
            aviso(ex.getMessage());
        } catch (SQLException ex) {
            erro(ex);
        }
    }

    private void remover() {
        if (idSelecionado == 0) {
            aviso("Selecione um produto na tabela.");
            return;
        }
        int opcao = JOptionPane.showConfirmDialog(this,
                "Remover o produto selecionado?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (opcao != JOptionPane.YES_OPTION) return;
        try {
            produtoDAO.remover(idSelecionado);
            limparFormulario();
            carregarTabela();
        } catch (SQLException ex) {
            erro(ex);
        }
    }

    private void limparFormulario() {
        idSelecionado = 0;
        txtNome.setText("");
        txtFabricante.setText("");
        txtPreco.setText("");
        txtEstoque.setText("");
        tabela.clearSelection();
    }

    private void aviso(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem);
    }

    private void erro(SQLException ex) {
        JOptionPane.showMessageDialog(this, "Erro no banco: " + ex.getMessage(),
                "Erro", JOptionPane.ERROR_MESSAGE);
    }
}