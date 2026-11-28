package dao;

import model.Cliente;
import java.sql.*;

public class ClienteDAO {

    public Cliente buscarPorCpf(String cpf) throws SQLException {
        String sql = "SELECT * FROM cliente WHERE cpf = ?";
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, cpf);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Cliente cli = new Cliente();
                    cli.setId(rs.getInt("id"));
                    cli.setNome(rs.getString("nome"));
                    cli.setCpf(rs.getString("cpf"));
                    return cli;
                }
            }
        }
        return null; // não encontrou
    }

    public Cliente inserir(Cliente cli) throws SQLException {
        String sql = "INSERT INTO cliente (nome, cpf) VALUES (?, ?)";
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cli.getNome());
            ps.setString(2, cli.getCpf());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) cli.setId(keys.getInt(1));
            }
        }
        return cli;
    }
}