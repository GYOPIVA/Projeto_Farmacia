package view;

import dao.ClienteDAO;
import model.Cliente;
import util.CpfUtil;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class TelaTotemIdentificacao extends JFrame {
    private static final Font FONTE = new Font("SansSerif", Font.PLAIN, 24);
    private static final Font FONTE_TITULO = new Font("SansSerif", Font.BOLD, 34);

    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final JTextField txtCpf = new JTextField(14);
    private final JTextField txtNome = new JTextField(20);

    public TelaTotemIdentificacao() {
        setTitle("Farmácia - Totem");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLayout(new GridBagLayout()); // centraliza o painel na tela

        JPanel painel = new JPanel(new GridLayout(0, 1, 12, 12));

        JLabel titulo = new JLabel("Bem-vindo! Identifique-se para comprar", SwingConstants.CENTER);
        titulo.setFont(FONTE_TITULO);

        JLabel lblCpf = new JLabel("CPF:");
        lblCpf.setFont(FONTE);
        txtCpf.setFont(FONTE);

        JLabel lblNome = new JLabel("Nome (somente no primeiro acesso):");
        lblNome.setFont(FONTE);
        txtNome.setFont(FONTE);

        JButton btnContinuar = new JButton("Continuar");
        btnContinuar.setFont(FONTE_TITULO);
        btnContinuar.addActionListener(e -> continuar());

        painel.add(titulo);
        painel.add(lblCpf);
        painel.add(txtCpf);
        painel.add(lblNome);
        painel.add(txtNome);
        painel.add(btnContinuar);

        add(painel);
    }

    private void continuar() {
        String cpf = CpfUtil.somenteNumeros(txtCpf.getText());

        if (!CpfUtil.valido(cpf)) {
            JOptionPane.showMessageDialog(this, "CPF inválido. Confira os números digitados.");
            return;
        }

        try {
            Cliente cliente = clienteDAO.buscarPorCpf(cpf);

            if (cliente == null) { // primeiro acesso: precisa do nome
                String nome = txtNome.getText().trim();
                if (nome.isEmpty()) {
                    JOptionPane.showMessageDialog(this,
                            "Primeiro acesso! Informe também o seu nome.");
                    return;
                }
                cliente = new Cliente();
                cliente.setNome(nome);
                cliente.setCpf(cpf);
                clienteDAO.inserir(cliente);
            }

            iniciarCompra(cliente);

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro no banco: " + ex.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void iniciarCompra(Cliente cliente) {
        new TelaTotemCompra(cliente).setVisible(true);
        dispose();
    }
}