package com.kasirapotek.dao;

import com.kasirapotek.model.Supplier;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SupplierDao {

    private final DatabaseHelper dbHelper = DatabaseHelper.getInstance();

    public List<Supplier> findAll() {
        List<Supplier> list = new ArrayList<>();
        String sql = "SELECT id, code, name, contact_person, phone, email, address, notes, created_at " +
                "FROM suppliers ORDER BY name";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("Gagal mengambil daftar supplier: " + e.getMessage());
        }
        return list;
    }

    public Supplier findById(int id) {
        String sql = "SELECT id, code, name, contact_person, phone, email, address, notes, created_at " +
                "FROM suppliers WHERE id = ?";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            System.err.println("Gagal mencari supplier: " + e.getMessage());
        }
        return null;
    }

    public void save(Supplier s) {
        String sql = "INSERT INTO suppliers (code, name, contact_person, phone, email, address, notes) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getCode());
            ps.setString(2, s.getName());
            ps.setString(3, s.getContactPerson());
            ps.setString(4, s.getPhone());
            ps.setString(5, s.getEmail());
            ps.setString(6, s.getAddress());
            ps.setString(7, s.getNotes());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Gagal menyimpan supplier: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void update(Supplier s) {
        String sql = "UPDATE suppliers SET code=?, name=?, contact_person=?, phone=?, email=?, address=?, notes=? WHERE id=?";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getCode());
            ps.setString(2, s.getName());
            ps.setString(3, s.getContactPerson());
            ps.setString(4, s.getPhone());
            ps.setString(5, s.getEmail());
            ps.setString(6, s.getAddress());
            ps.setString(7, s.getNotes());
            ps.setInt(8, s.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Gagal mengupdate supplier: " + e.getMessage());
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM suppliers WHERE id = ?";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Gagal menghapus supplier: " + e.getMessage());
        }
    }

    public boolean codeExists(String code) {
        String sql = "SELECT COUNT(*) FROM suppliers WHERE code = ?";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Gagal cek kode supplier: " + e.getMessage());
        }
        return false;
    }

    private Supplier mapRow(ResultSet rs) throws SQLException {
        return new Supplier(
                rs.getInt("id"),
                rs.getString("code"),
                rs.getString("name"),
                rs.getString("contact_person"),
                rs.getString("phone"),
                rs.getString("email"),
                rs.getString("address"),
                rs.getString("notes"),
                rs.getString("created_at")
        );
    }
}
