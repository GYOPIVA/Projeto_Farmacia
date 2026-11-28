package view;

import javax.swing.*;
import java.awt.*;

public class TelaInicial extends JFrame {

    public TelaInicial() {
        setTitle("Sistema de Farmácia");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setLayout(new GridLayout(3, 1, 12, 12));

        JLabel titulo = new JLabel("Sistema de Farmácia", SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 28));

        JButton btnAdmin = new JButton("Administrador");
        JButton btnTotem = new JButton("Totem de vendas");
        btnAdmin.setFont(new Font("SansSerif", Font.PLAIN, 20));
        btnTotem.setFont(new Font("SansSerif", Font.PLAIN, 20));

        btnAdmin.addActionListener(e -> {
            new TelaLoginAdmin().setVisible(true);
            dispose();
        });
        btnTotem.addActionListener(e -> {
            new TelaTotemIdentificacao().setVisible(true);
            dispose();
        });

        add(titulo);
        add(btnAdmin);
        add(btnTotem);

        setSize(420, 320);
        setLocationRelativeTo(null);
    }
}