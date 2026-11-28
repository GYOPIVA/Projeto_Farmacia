package dao;

import java.sql.*;

public class AdministradorDAO {

    public boolean autenticar(String usuario, String senha) throws SQLException {
        String sql = "SELECT 1 FROM administrador WHERE usuario = ? AND senha = ?";
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, usuario);
            ps.setString(2, senha);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}