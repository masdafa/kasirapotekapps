package com.kasirapotek.dao;

import com.kasirapotek.model.Medicine;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MedicineDao {

    private final DatabaseHelper dbHelper = DatabaseHelper.getInstance();

    public List<Medicine> findAll() {
        List<Medicine> list = new ArrayList<>();
        String sql = "SELECT id, code, name, category, purchase_price, selling_price, stock, unit, " +
                     "expiry_date, description, created_at FROM medicines ORDER BY name";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapRow(rs));
            }

        } catch (SQLException e) {
            System.err.println("Gagal mengambil daftar obat: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    public List<Medicine> search(String keyword) {
        List<Medicine> list = new ArrayList<>();
        String sql = "SELECT id, code, name, category, purchase_price, selling_price, stock, unit, " +
                     "expiry_date, description, created_at FROM medicines " +
                     "WHERE name LIKE ? OR code LIKE ? ORDER BY name";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String pattern = "%" + keyword + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }

        } catch (SQLException e) {
            System.err.println("Gagal mencari obat: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    public Medicine findById(int id) {
        String sql = "SELECT id, code, name, category, purchase_price, selling_price, stock, unit, " +
                     "expiry_date, description, created_at FROM medicines WHERE id = ?";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }

        } catch (SQLException e) {
            System.err.println("Gagal mencari obat berdasarkan ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public Medicine findByCode(String code) {
        String sql = "SELECT id, code, name, category, purchase_price, selling_price, stock, unit, " +
                     "expiry_date, description, created_at FROM medicines WHERE code = ?";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }

        } catch (SQLException e) {
            System.err.println("Gagal mencari obat berdasarkan kode: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public void save(Medicine med) {
        String sql = "INSERT INTO medicines (code, name, category, purchase_price, selling_price, " +
                     "stock, unit, expiry_date, description) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, med.getCode());
            ps.setString(2, med.getName());
            ps.setString(3, med.getCategory());
            ps.setDouble(4, med.getPurchasePrice());
            ps.setDouble(5, med.getSellingPrice());
            ps.setInt(6, med.getStock());
            ps.setString(7, med.getUnit());
            ps.setString(8, med.getExpiryDate());
            ps.setString(9, med.getDescription());
            ps.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Gagal menyimpan obat: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void update(Medicine med) {
        String sql = "UPDATE medicines SET code = ?, name = ?, category = ?, purchase_price = ?, " +
                     "selling_price = ?, stock = ?, unit = ?, expiry_date = ?, description = ? WHERE id = ?";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, med.getCode());
            ps.setString(2, med.getName());
            ps.setString(3, med.getCategory());
            ps.setDouble(4, med.getPurchasePrice());
            ps.setDouble(5, med.getSellingPrice());
            ps.setInt(6, med.getStock());
            ps.setString(7, med.getUnit());
            ps.setString(8, med.getExpiryDate());
            ps.setString(9, med.getDescription());
            ps.setInt(10, med.getId());
            ps.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Gagal mengupdate obat: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM medicines WHERE id = ?";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Gagal menghapus obat: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public List<Medicine> findLowStock(int threshold) {
        List<Medicine> list = new ArrayList<>();
        String sql = "SELECT id, code, name, category, purchase_price, selling_price, stock, unit, " +
                     "expiry_date, description, created_at FROM medicines WHERE stock <= ? ORDER BY stock ASC";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, threshold);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }

        } catch (SQLException e) {
            System.err.println("Gagal mencari obat stok rendah: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    public boolean codeExists(String code) {
        String sql = "SELECT COUNT(*) FROM medicines WHERE code = ?";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }

        } catch (SQLException e) {
            System.err.println("Gagal mengecek kode obat: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    public int getTotalCount() {
        String sql = "SELECT COUNT(*) FROM medicines";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            System.err.println("Gagal menghitung jumlah obat: " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }

    public List<Medicine> findExpiringSoon(int days) {
        List<Medicine> list = new ArrayList<>();
        String sql = "SELECT id, code, name, category, purchase_price, selling_price, stock, unit, " +
                     "expiry_date, description, created_at FROM medicines " +
                     "WHERE expiry_date IS NOT NULL AND expiry_date != '' " +
                     "AND DATE(expiry_date) <= DATE('now', '+' || ? || ' days', 'localtime') " +
                     "ORDER BY expiry_date ASC";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, days);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Gagal mencari obat kadaluarsa: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    public double getTotalInventoryValue() {
        String sql = "SELECT COALESCE(SUM(stock * purchase_price), 0) FROM medicines";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            System.err.println("Gagal menghitung nilai inventory: " + e.getMessage());
        }
        return 0;
    }

    private Medicine mapRow(ResultSet rs) throws SQLException {
        return new Medicine(
                rs.getInt("id"),
                rs.getString("code"),
                rs.getString("name"),
                rs.getString("category"),
                rs.getDouble("purchase_price"),
                rs.getDouble("selling_price"),
                rs.getInt("stock"),
                rs.getString("unit"),
                rs.getString("expiry_date"),
                rs.getString("description"),
                rs.getString("created_at")
        );
    }
}
