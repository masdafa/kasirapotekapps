package com.kasirapotek.dao;

import com.kasirapotek.model.StockAdjustment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StockAdjustmentDao {

    private final DatabaseHelper dbHelper = DatabaseHelper.getInstance();

    public void save(StockAdjustment adj) {
        String insertAdj = "INSERT INTO stock_adjustments (medicine_id, medicine_name, type, " +
                "quantity_before, quantity_change, quantity_after, reason, user_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        String updateStock;
        if (StockAdjustment.TYPE_TAMBAH.equals(adj.getType())) {
            updateStock = "UPDATE medicines SET stock = stock + ? WHERE id = ?";
        } else if (StockAdjustment.TYPE_KURANG.equals(adj.getType())) {
            updateStock = "UPDATE medicines SET stock = stock - ? WHERE id = ?";
        } else {
            // OPNAME - set to exact value
            updateStock = "UPDATE medicines SET stock = ? WHERE id = ?";
        }

        Connection conn = null;
        try {
            conn = dbHelper.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(insertAdj)) {
                ps.setInt(1, adj.getMedicineId());
                ps.setString(2, adj.getMedicineName());
                ps.setString(3, adj.getType());
                ps.setInt(4, adj.getQuantityBefore());
                ps.setInt(5, adj.getQuantityChange());
                ps.setInt(6, adj.getQuantityAfter());
                ps.setString(7, adj.getReason());
                ps.setInt(8, adj.getUserId());
                ps.executeUpdate();
            }

            try (PreparedStatement ps = conn.prepareStatement(updateStock)) {
                if (StockAdjustment.TYPE_OPNAME.equals(adj.getType())) {
                    ps.setInt(1, adj.getQuantityAfter());
                } else {
                    ps.setInt(1, Math.abs(adj.getQuantityChange()));
                }
                ps.setInt(2, adj.getMedicineId());
                ps.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            System.err.println("Gagal menyimpan penyesuaian stok: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) { e.printStackTrace(); }
            }
        }
    }

    public List<StockAdjustment> findAll() {
        List<StockAdjustment> list = new ArrayList<>();
        String sql = "SELECT sa.id, sa.medicine_id, sa.medicine_name, sa.type, sa.quantity_before, " +
                "sa.quantity_change, sa.quantity_after, sa.reason, sa.user_id, u.full_name AS user_name, sa.created_at " +
                "FROM stock_adjustments sa JOIN users u ON sa.user_id = u.id " +
                "ORDER BY sa.created_at DESC";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("Gagal mengambil riwayat stok: " + e.getMessage());
        }
        return list;
    }

    public List<StockAdjustment> findByMedicineId(int medicineId) {
        List<StockAdjustment> list = new ArrayList<>();
        String sql = "SELECT sa.id, sa.medicine_id, sa.medicine_name, sa.type, sa.quantity_before, " +
                "sa.quantity_change, sa.quantity_after, sa.reason, sa.user_id, u.full_name AS user_name, sa.created_at " +
                "FROM stock_adjustments sa JOIN users u ON sa.user_id = u.id " +
                "WHERE sa.medicine_id = ? ORDER BY sa.created_at DESC";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, medicineId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Gagal mengambil riwayat stok obat: " + e.getMessage());
        }
        return list;
    }

    private StockAdjustment mapRow(ResultSet rs) throws SQLException {
        return new StockAdjustment(
                rs.getInt("id"),
                rs.getInt("medicine_id"),
                rs.getString("medicine_name"),
                rs.getString("type"),
                rs.getInt("quantity_before"),
                rs.getInt("quantity_change"),
                rs.getInt("quantity_after"),
                rs.getString("reason"),
                rs.getInt("user_id"),
                rs.getString("user_name"),
                rs.getString("created_at")
        );
    }
}
