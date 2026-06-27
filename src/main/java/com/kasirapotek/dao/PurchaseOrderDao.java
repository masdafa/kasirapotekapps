package com.kasirapotek.dao;

import com.kasirapotek.model.PurchaseOrder;
import com.kasirapotek.model.PurchaseOrderItem;

import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class PurchaseOrderDao {

    private final DatabaseHelper dbHelper = DatabaseHelper.getInstance();

    public void save(PurchaseOrder po) {
        String insertPo = "INSERT INTO purchase_orders (po_number, supplier_id, supplier_name, status, total_amount, notes, user_id) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        String insertItem = "INSERT INTO purchase_order_items (po_id, medicine_id, medicine_name, quantity, purchase_price, subtotal) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = dbHelper.getConnection();
            conn.setAutoCommit(false);

            int poId;
            try (PreparedStatement ps = conn.prepareStatement(insertPo, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, po.getPoNumber());
                ps.setInt(2, po.getSupplierId());
                ps.setString(3, po.getSupplierName());
                ps.setString(4, po.getStatus() != null ? po.getStatus() : PurchaseOrder.STATUS_PENDING);
                ps.setDouble(5, po.getTotalAmount());
                ps.setString(6, po.getNotes());
                ps.setInt(7, po.getUserId());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        poId = keys.getInt(1);
                        po.setId(poId);
                    } else {
                        throw new SQLException("Gagal mendapatkan ID PO.");
                    }
                }
            }

            if (po.getItems() != null) {
                try (PreparedStatement psItem = conn.prepareStatement(insertItem)) {
                    for (PurchaseOrderItem item : po.getItems()) {
                        psItem.setInt(1, poId);
                        psItem.setInt(2, item.getMedicineId());
                        psItem.setString(3, item.getMedicineName());
                        psItem.setInt(4, item.getQuantity());
                        psItem.setDouble(5, item.getPurchasePrice());
                        psItem.setDouble(6, item.getSubtotal());
                        psItem.addBatch();
                    }
                    psItem.executeBatch();
                }
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            System.err.println("Gagal menyimpan PO: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException e) { e.printStackTrace(); }
            }
        }
    }

    /** Mark PO as received and add stock to all medicines */
    public void receivePurchaseOrder(int poId) {
        String updatePo = "UPDATE purchase_orders SET status = ?, received_date = datetime('now','localtime') WHERE id = ?";
        String updateStock = "UPDATE medicines SET stock = stock + ? WHERE id = ?";

        Connection conn = null;
        try {
            conn = dbHelper.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(updatePo)) {
                ps.setString(1, PurchaseOrder.STATUS_RECEIVED);
                ps.setInt(2, poId);
                ps.executeUpdate();
            }

            List<PurchaseOrderItem> items = findItemsByPoId(conn, poId);
            try (PreparedStatement ps = conn.prepareStatement(updateStock)) {
                for (PurchaseOrderItem item : items) {
                    ps.setInt(1, item.getQuantity());
                    ps.setInt(2, item.getMedicineId());
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            System.err.println("Gagal menerima PO: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException e) { e.printStackTrace(); }
            }
        }
    }

    public void cancelPurchaseOrder(int poId) {
        String sql = "UPDATE purchase_orders SET status = ? WHERE id = ? AND status = 'PENDING'";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, PurchaseOrder.STATUS_CANCELLED);
            ps.setInt(2, poId);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Gagal membatalkan PO: " + e.getMessage());
        }
    }

    public List<PurchaseOrder> findAll() {
        List<PurchaseOrder> list = new ArrayList<>();
        String sql = "SELECT po.id, po.po_number, po.supplier_id, po.supplier_name, po.status, " +
                "po.total_amount, po.notes, po.order_date, po.received_date, po.user_id, u.full_name AS user_name " +
                "FROM purchase_orders po JOIN users u ON po.user_id = u.id " +
                "ORDER BY po.order_date DESC";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapPoRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("Gagal mengambil daftar PO: " + e.getMessage());
        }
        return list;
    }

    public PurchaseOrder findById(int id) {
        String sql = "SELECT po.id, po.po_number, po.supplier_id, po.supplier_name, po.status, " +
                "po.total_amount, po.notes, po.order_date, po.received_date, po.user_id, u.full_name AS user_name " +
                "FROM purchase_orders po JOIN users u ON po.user_id = u.id WHERE po.id = ?";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    PurchaseOrder po = mapPoRow(rs);
                    po.setItems(findItemsByPoId(conn, id));
                    return po;
                }
            }
        } catch (SQLException e) {
            System.err.println("Gagal mencari PO: " + e.getMessage());
        }
        return null;
    }

    public List<PurchaseOrderItem> findItemsByPoId(Connection conn, int poId) throws SQLException {
        List<PurchaseOrderItem> items = new ArrayList<>();
        String sql = "SELECT id, po_id, medicine_id, medicine_name, quantity, purchase_price, subtotal " +
                "FROM purchase_order_items WHERE po_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, poId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    PurchaseOrderItem item = new PurchaseOrderItem();
                    item.setId(rs.getInt("id"));
                    item.setPoId(rs.getInt("po_id"));
                    item.setMedicineId(rs.getInt("medicine_id"));
                    item.setMedicineName(rs.getString("medicine_name"));
                    item.setQuantity(rs.getInt("quantity"));
                    item.setPurchasePrice(rs.getDouble("purchase_price"));
                    item.setSubtotal(rs.getDouble("subtotal"));
                    items.add(item);
                }
            }
        }
        return items;
    }

    public String generatePoNumber() {
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String sql = "SELECT COUNT(*) FROM purchase_orders WHERE DATE(order_date) = DATE('now','localtime')";
        int seq = 1;
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) seq = rs.getInt(1) + 1;
        } catch (SQLException e) {
            System.err.println("Gagal generate PO number: " + e.getMessage());
        }
        return String.format("PO-%s-%04d", today, seq);
    }

    private PurchaseOrder mapPoRow(ResultSet rs) throws SQLException {
        PurchaseOrder po = new PurchaseOrder();
        po.setId(rs.getInt("id"));
        po.setPoNumber(rs.getString("po_number"));
        po.setSupplierId(rs.getInt("supplier_id"));
        po.setSupplierName(rs.getString("supplier_name"));
        po.setStatus(rs.getString("status"));
        po.setTotalAmount(rs.getDouble("total_amount"));
        po.setNotes(rs.getString("notes"));
        po.setOrderDate(rs.getString("order_date"));
        po.setReceivedDate(rs.getString("received_date"));
        po.setUserId(rs.getInt("user_id"));
        po.setUserName(rs.getString("user_name"));
        return po;
    }
}
