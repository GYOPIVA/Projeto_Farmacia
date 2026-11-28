package view;

import dao.AdministradorDAO;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class TelaLoginAdmin extends JFrame {
    private final JTextField txtUsuario = new JTextField(15);
    private final JPasswordField txtSenha = new JPasswordField(15);

    public TelaLoginAdmin() {
        setTitle("Login - Administrador");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        setLayout(new GridLayout(3, 2, 8, 8));

        add(new JLabel("Usuário:"));
        add(txtUsuario);
        add(new JLabel("Senha:"));
        add(txtSenha);

        JButton btnEntrar = new JButton("Entrar");
        btnEntrar.addActionListener(e -> entrar());
        add(new JLabel());
        add(btnEntrar);

        pack();
        setLocationRelativeTo(null);
    }

    private void entrar() {
        try {
            String senha = new String(txtSenha.getPassword());
            if (new AdministradorDAO().autenticar(txtUsuario.getText().trim(), senha)) {
                new TelaAdmin().setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Usuário ou senha inválidos.");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro no banco: " + ex.getMessage());
        }
    }
}