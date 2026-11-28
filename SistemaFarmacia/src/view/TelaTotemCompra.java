package view;

import dao.ProdutoDAO;
import dao.VendaDAO;
import model.Cliente;
import model.ItemCarrinho;
import model.Produto;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TelaTotemCompra extends JFrame {
    private static final Font FONTE = new Font("SansSerif", Font.PLAIN, 20);
    private static final Font FONTE_TITULO = new Font("SansSerif", Font.BOLD, 28);

    private final Cliente cliente;
    private final ProdutoDAO produtoDAO = new ProdutoDAO();
    private final VendaDAO vendaDAO = new VendaDAO();

    private final List<Produto> catalogo = new ArrayList<>();
    private final List<ItemCarrinho> carrinho = new ArrayList<>();

    private final DefaultTableModel modeloCatalogo = naoEditavel("Nome", "Fabricante", "Preço", "Estoque");
    private final DefaultTableModel modeloCarrinho = naoEditavel("Produto", "Qtd", "Subtotal");
    private final JTable tabelaCatalogo = new JTable(modeloCatalogo);
    private final JTable tabelaCarrinho = new JTable(modeloCarrinho);

    private final JTextField txtBusca = new JTextField(15);
    private final JSpinner spnQuantidade = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
    private final JLabel lblTotal = new JLabel("Total: R$ 0,00");

    public TelaTotemCompra(Cliente cliente) {
        this.cliente = cliente;

        setTitle("Farmácia - Totem");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        setLayout(new BorderLayout(10, 10));

        JLabel boasVindas = new JLabel("Olá, " + cliente.getNome() + "! Escolha seus medicamentos:");
        boasVindas.setFont(FONTE_TITULO);
        add(boasVindas, BorderLayout.NORTH);

        JPanel centro = new JPanel(new GridLayout(1, 2, 12, 0));
        centro.add(montarPainelCatalogo());
        centro.add(montarPainelCarrinho());
        add(centro, BorderLayout.CENTER);

        carregarCatalogo();
    }

    // ---------- Montagem da tela ----------

    private JPanel montarPainelCatalogo() {
        JPanel painel = new JPanel(new BorderLayout(8, 8));
        painel.setBorder(BorderFactory.createTitledBorder("Medicamentos"));

        txtBusca.setFont(FONTE);
        JButton btnBuscar = botao("Buscar");
        btnBuscar.addActionListener(e -> carregarCatalogo());
        JPanel busca = new JPanel(new FlowLayout(FlowLayout.LEFT));
        busca.add(txtBusca);
        busca.add(btnBuscar);

        configurarTabela(tabelaCatalogo);

        JLabel lblQtd = new JLabel("Quantidade:");
        lblQtd.setFont(FONTE);
        spnQuantidade.setFont(FONTE);
        JButton btnAdicionar = botao("Adicionar ao carrinho");
        btnAdicionar.addActionListener(e -> adicionarAoCarrinho());
        JPanel adicionar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        adicionar.add(lblQtd);
        adicionar.add(spnQuantidade);
        adicionar.add(btnAdicionar);

        painel.add(busca, BorderLayout.NORTH);
        painel.add(new JScrollPane(tabelaCatalogo), BorderLayout.CENTER);
        painel.add(adicionar, BorderLayout.SOUTH);
        return painel;
    }

    private JPanel montarPainelCarrinho() {
        JPanel painel = new JPanel(new BorderLayout(8, 8));
        painel.setBorder(BorderFactory.createTitledBorder("Carrinho"));

        configurarTabela(tabelaCarrinho);
        lblTotal.setFont(FONTE_TITULO);

        JButton btnRemover = botao("Remover item");
        JButton btnCancelar = botao("Cancelar");
        JButton btnFinalizar = botao("Finalizar compra");
        btnRemover.addActionListener(e -> removerItem());
        btnCancelar.addActionListener(e -> cancelar());
        btnFinalizar.addActionListener(e -> finalizar());

        JPanel botoes = new JPanel(new GridLayout(1, 3, 8, 8));
        botoes.add(btnRemover);
        botoes.add(btnCancelar);
        botoes.add(btnFinalizar);

        JPanel rodape = new JPanel(new GridLayout(0, 1, 8, 8));
        rodape.add(lblTotal);
        rodape.add(botoes);

        painel.add(new JScrollPane(tabelaCarrinho), BorderLayout.CENTER);
        painel.add(rodape, BorderLayout.SOUTH);
        return painel;
    }

    // ---------- Ações ----------

    private void carregarCatalogo() {
        try {
            catalogo.clear();
            modeloCatalogo.setRowCount(0);
            for (Produto p : produtoDAO.listar(txtBusca.getText().trim())) {
                if (p.getEstoque() > 0) { // só mostra o que tem em estoque
                    catalogo.add(p);
                    modeloCatalogo.addRow(new Object[]{
                            p.getNome(), p.getFabricante(), formatar(p.getPreco()), p.getEstoque()
                    });
                }
            }
        } catch (SQLException ex) {
            erro(ex);
        }
    }

    private void adicionarAoCarrinho() {
        int linha = tabelaCatalogo.getSelectedRow();
        if (linha < 0) {
            aviso("Selecione um medicamento na lista.");
            return;
        }
        Produto p = catalogo.get(linha);
        int quantidade = (int) spnQuantidade.getValue();

        ItemCarrinho existente = null;
        for (ItemCarrinho i : carrinho) {
            if (i.getProduto().getId() == p.getId()) {
                existente = i;
            }
        }

        int novaQuantidade = quantidade + (existente == null ? 0 : existente.getQuantidade());
        if (novaQuantidade > p.getEstoque()) {
            aviso("Estoque insuficiente. Disponível: " + p.getEstoque());
            return;
        }

        if (existente == null) {
            carrinho.add(new ItemCarrinho(p, quantidade));
        } else {
            existente.setQuantidade(novaQuantidade);
        }
        atualizarCarrinho();
        spnQuantidade.setValue(1);
    }

    private void removerItem() {
        int linha = tabelaCarrinho.getSelectedRow();
        if (linha < 0) {
            aviso("Selecione um item do carrinho para remover.");
            return;
        }
        carrinho.remove(linha);
        atualizarCarrinho();
    }

    private void finalizar() {
        if (carrinho.isEmpty()) {
            aviso("O carrinho está vazio.");
            return;
        }
        double total = calcularTotal();
        try {
            int numeroPedido = vendaDAO.finalizarVenda(cliente, carrinho);
            JOptionPane.showMessageDialog(this,
                    "Compra finalizada!\nPedido nº " + numeroPedido + "\nTotal: " + formatar(total)
                            + "\nObrigado, " + cliente.getNome() + "!");
            novoAtendimento();
        } catch (SQLException ex) {
            erro(ex);
            carregarCatalogo(); // o estoque pode ter mudado
        }
    }

    private void cancelar() {
        int opcao = JOptionPane.showConfirmDialog(this,
                "Cancelar a compra e voltar ao início?", "Cancelar", JOptionPane.YES_NO_OPTION);
        if (opcao == JOptionPane.YES_OPTION) {
            novoAtendimento();
        }
    }

    private void novoAtendimento() {
        new TelaTotemIdentificacao().setVisible(true);
        dispose();
    }

    // ---------- Auxiliares ----------

    private void atualizarCarrinho() {
        modeloCarrinho.setRowCount(0);
        for (ItemCarrinho i : carrinho) {
            modeloCarrinho.addRow(new Object[]{
                    i.getProduto().getNome(), i.getQuantidade(), formatar(i.getSubtotal())
            });
        }
        lblTotal.setText("Total: " + formatar(calcularTotal()));
    }

    private double calcularTotal() {
        double total = 0;
        for (ItemCarrinho i : carrinho) {
            total += i.getSubtotal();
        }
        return total;
    }

    private static String formatar(double valor) {
        return String.format(Locale.forLanguageTag("pt-BR"), "R$ %.2f", valor);
    }

    private static DefaultTableModel naoEditavel(String... colunas) {
        return new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
    }

    private void configurarTabela(JTable tabela) {
        tabela.setFont(FONTE);
        tabela.setRowHeight(34);
        tabela.getTableHeader().setFont(FONTE);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    }

    private JButton botao(String texto) {
        JButton b = new JButton(texto);
        b.setFont(FONTE);
        return b;
    }

    private void aviso(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem);
    }

    private void erro(SQLException ex) {
        JOptionPane.showMessageDialog(this, "Erro: " + ex.getMessage(),
                "Erro", JOptionPane.ERROR_MESSAGE);
    }
}