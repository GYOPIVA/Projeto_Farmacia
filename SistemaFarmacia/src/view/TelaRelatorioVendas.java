package view;

import dao.VendaDAO;
import model.ItemVendaResumo;
import model.VendaResumo;
import util.CpfUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TelaRelatorioVendas extends JFrame {
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final VendaDAO vendaDAO = new VendaDAO();
    private final List<VendaResumo> vendas = new ArrayList<>();

    private final DefaultTableModel modeloVendas =
            naoEditavel("Pedido", "Data/hora", "Cliente", "CPF", "Total");
    private final DefaultTableModel modeloItens =
            naoEditavel("Produto", "Qtd", "Preço unit.", "Subtotal");
    private final JTable tabelaVendas = new JTable(modeloVendas);
    private final JTable tabelaItens = new JTable(modeloItens);
    private final JLabel lblResumo = new JLabel(" ");

    public TelaRelatorioVendas() {
        setTitle("Relatório de vendas");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE); // fecha só esta janela
        setSize(850, 560);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        lblResumo.setFont(lblResumo.getFont().deriveFont(Font.BOLD, 15f));
        lblResumo.setBorder(BorderFactory.createEmptyBorder(8, 10, 0, 10));
        add(lblResumo, BorderLayout.NORTH);

        tabelaVendas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelaVendas.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) carregarItens();
        });

        JScrollPane painelVendas = new JScrollPane(tabelaVendas);
        painelVendas.setBorder(BorderFactory.createTitledBorder("Vendas"));
        JScrollPane painelItens = new JScrollPane(tabelaItens);
        painelItens.setBorder(BorderFactory.createTitledBorder("Itens da venda selecionada"));

        JSplitPane divisor = new JSplitPane(JSplitPane.VERTICAL_SPLIT, painelVendas, painelItens);
        divisor.setResizeWeight(0.55);
        add(divisor, BorderLayout.CENTER);

        JButton btnAtualizar = new JButton("Atualizar");
        JButton btnFechar = new JButton("Fechar");
        btnAtualizar.addActionListener(e -> carregarVendas());
        btnFechar.addActionListener(e -> dispose());
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botoes.add(btnAtualizar);
        botoes.add(btnFechar);
        add(botoes, BorderLayout.SOUTH);

        carregarVendas();
    }

    private void carregarVendas() {
        try {
            vendas.clear();
            vendas.addAll(vendaDAO.listarVendas());

            modeloVendas.setRowCount(0);
            modeloItens.setRowCount(0);

            double soma = 0;
            for (VendaResumo v : vendas) {
                modeloVendas.addRow(new Object[]{
                        v.getId(),
                        v.getDataHora().format(FORMATO_DATA),
                        v.getNomeCliente(),
                        CpfUtil.formatar(v.getCpf()),
                        formatar(v.getTotal())
                });
                soma += v.getTotal();
            }
            lblResumo.setText("Vendas: " + vendas.size() + "   |   Faturamento total: " + formatar(soma));
        } catch (SQLException ex) {
            erro(ex);
        }
    }

    private void carregarItens() {
        modeloItens.setRowCount(0);
        int linha = tabelaVendas.getSelectedRow();
        if (linha < 0) return;
        try {
            for (ItemVendaResumo i : vendaDAO.listarItens(vendas.get(linha).getId())) {
                modeloItens.addRow(new Object[]{
                        i.getNomeProduto(),
                        i.getQuantidade(),
                        formatar(i.getPrecoUnitario()),
                        formatar(i.getSubtotal())
                });
            }
        } catch (SQLException ex) {
            erro(ex);
        }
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

    private void erro(SQLException ex) {
        JOptionPane.showMessageDialog(this, "Erro no banco: " + ex.getMessage(),
                "Erro", JOptionPane.ERROR_MESSAGE);
    }
}