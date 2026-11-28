package dao;

import model.Cliente;
import model.ItemCarrinho;
import model.ItemVendaResumo;
import model.VendaResumo;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VendaDAO {

    public int finalizarVenda(Cliente cliente, List<ItemCarrinho> itens) throws SQLException {
        double total = 0;
        for (ItemCarrinho i : itens) {
            total += i.getSubtotal();
        }

        String sqlVenda = "INSERT INTO venda (id_cliente, data_hora, total) VALUES (?, ?, ?)";
        String sqlItem = "INSERT INTO item_venda (id_venda, id_produto, quantidade, preco_unitario) "
                + "VALUES (?, ?, ?, ?)";
        String sqlEstoque = "UPDATE produto SET estoque = estoque - ? WHERE id = ? AND estoque >= ?";

        try (Connection c = Conexao.getConexao()) {
            c.setAutoCommit(false);
            try {
                int idVenda;
                try (PreparedStatement ps = c.prepareStatement(sqlVenda, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, cliente.getId());
                    ps.setTimestamp(2, new Timestamp(System.currentTimeMillis()));
                    ps.setDouble(3, total);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        idVenda = keys.getInt(1);
                    }
                }

                try (PreparedStatement psItem = c.prepareStatement(sqlItem);
                     PreparedStatement psEstoque = c.prepareStatement(sqlEstoque)) {
                    for (ItemCarrinho i : itens) {
                        // Dá baixa só se ainda houver estoque suficiente
                        psEstoque.setInt(1, i.getQuantidade());
                        psEstoque.setInt(2, i.getProduto().getId());
                        psEstoque.setInt(3, i.getQuantidade());
                        if (psEstoque.executeUpdate() == 0) {
                            throw new SQLException("Estoque insuficiente para: " + i.getProduto().getNome());
                        }

                        psItem.setInt(1, idVenda);
                        psItem.setInt(2, i.getProduto().getId());
                        psItem.setInt(3, i.getQuantidade());
                        psItem.setDouble(4, i.getProduto().getPreco());
                        psItem.executeUpdate();
                    }
                }

                c.commit();
                return idVenda;

            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public List<VendaResumo> listarVendas() throws SQLException {
        String sql = "SELECT v.id, v.data_hora, v.total, c.nome, c.cpf "
                + "FROM venda v JOIN cliente c ON c.id = v.id_cliente "
                + "ORDER BY v.data_hora DESC";
        List<VendaResumo> lista = new ArrayList<>();
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new VendaResumo(
                        rs.getInt("id"),
                        rs.getTimestamp("data_hora").toLocalDateTime(),
                        rs.getString("nome"),
                        rs.getString("cpf"),
                        rs.getDouble("total")));
            }
        }
        return lista;
    }

    public List<ItemVendaResumo> listarItens(int idVenda) throws SQLException {
        String sql = "SELECT p.nome, iv.quantidade, iv.preco_unitario "
                + "FROM item_venda iv JOIN produto p ON p.id = iv.id_produto "
                + "WHERE iv.id_venda = ?";
        List<ItemVendaResumo> lista = new ArrayList<>();
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idVenda);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new ItemVendaResumo(
                            rs.getString("nome"),
                            rs.getInt("quantidade"),
                            rs.getDouble("preco_unitario")));
                }
            }
        }
        return lista;
    }
}