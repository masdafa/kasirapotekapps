package com.kasirapotek.dao;

import com.kasirapotek.model.Transaction;
import com.kasirapotek.model.TransactionItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class TransactionDao {

    private final DatabaseHelper dbHelper = DatabaseHelper.getInstance();

    public void save(Transaction tx) {
        String insertTx = "INSERT INTO transactions (invoice_number, user_id, total_amount, " +
                           "discount_amount, payment_amount, change_amount, payment_method) VALUES (?, ?, ?, ?, ?, ?, ?)";
        String insertItem = "INSERT INTO transaction_items (transaction_id, medicine_id, medicine_name, " +
                             "quantity, price, subtotal) VALUES (?, ?, ?, ?, ?, ?)";
        String updateStock = "UPDATE medicines SET stock = stock - ? WHERE id = ?";

        Connection conn = null;
        try {
            conn = dbHelper.getConnection();
            conn.setAutoCommit(false);

            int txId;
            try (PreparedStatement ps = conn.prepareStatement(insertTx, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, tx.getInvoiceNumber());
                ps.setInt(2, tx.getUserId());
                ps.setDouble(3, tx.getTotalAmount());
                ps.setDouble(4, tx.getDiscountAmount());
                ps.setDouble(5, tx.getPaymentAmount());
                ps.setDouble(6, tx.getChangeAmount());
                ps.setString(7, tx.getPaymentMethod());
                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        txId = keys.getInt(1);
                        tx.setId(txId);
                    } else {
                        throw new SQLException("Gagal mendapatkan ID transaksi.");
                    }
                }
            }

            try (PreparedStatement psItem = conn.prepareStatement(insertItem);
                 PreparedStatement psStock = conn.prepareStatement(updateStock)) {

                for (TransactionItem item : tx.getItems()) {
                    item.setTransactionId(txId);

                    psItem.setInt(1, txId);
                    psItem.setInt(2, item.getMedicineId());
                    psItem.setString(3, item.getMedicineName());
                    psItem.setInt(4, item.getQuantity());
                    psItem.setDouble(5, item.getPrice());
                    psItem.setDouble(6, item.getSubtotal());
                    psItem.addBatch();

                    psStock.setInt(1, item.getQuantity());
                    psStock.setInt(2, item.getMedicineId());
                    psStock.addBatch();
                }

                psItem.executeBatch();
                psStock.executeBatch();
            }

            conn.commit();

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    System.err.println("Gagal rollback transaksi: " + ex.getMessage());
                    ex.printStackTrace();
                }
            }
            System.err.println("Gagal menyimpan transaksi: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    System.err.println("Gagal menutup koneksi: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        }
    }

    public List<Transaction> findAll() {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT t.id, t.invoice_number, t.user_id, u.full_name AS user_name, " +
                     "t.total_amount, t.discount_amount, t.payment_amount, t.change_amount, t.payment_method, t.transaction_date " +
                     "FROM transactions t JOIN users u ON t.user_id = u.id " +
                     "ORDER BY t.transaction_date DESC";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapTransactionRow(rs));
            }

        } catch (SQLException e) {
            System.err.println("Gagal mengambil daftar transaksi: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    public List<Transaction> findByDateRange(String startDate, String endDate) {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT t.id, t.invoice_number, t.user_id, u.full_name AS user_name, " +
                     "t.total_amount, t.discount_amount, t.payment_amount, t.change_amount, t.payment_method, t.transaction_date " +
                     "FROM transactions t JOIN users u ON t.user_id = u.id " +
                     "WHERE DATE(t.transaction_date) BETWEEN ? AND ? " +
                     "ORDER BY t.transaction_date DESC";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, startDate);
            ps.setString(2, endDate);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapTransactionRow(rs));
                }
            }

        } catch (SQLException e) {
            System.err.println("Gagal mencari transaksi berdasarkan tanggal: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    public Transaction findById(int id) {
        String sql = "SELECT t.id, t.invoice_number, t.user_id, u.full_name AS user_name, " +
                     "t.total_amount, t.discount_amount, t.payment_amount, t.change_amount, t.payment_method, t.transaction_date " +
                     "FROM transactions t JOIN users u ON t.user_id = u.id " +
                     "WHERE t.id = ?";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Transaction tx = mapTransactionRow(rs);
                    tx.setItems(findItemsByTransactionId(tx.getId()));
                    return tx;
                }
            }

        } catch (SQLException e) {
            System.err.println("Gagal mencari transaksi berdasarkan ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public List<TransactionItem> findItemsByTransactionId(int transactionId) {
        List<TransactionItem> items = new ArrayList<>();
        String sql = "SELECT id, transaction_id, medicine_id, medicine_name, quantity, price, subtotal " +
                     "FROM transaction_items WHERE transaction_id = ?";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, transactionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(new TransactionItem(
                            rs.getInt("id"),
                            rs.getInt("transaction_id"),
                            rs.getInt("medicine_id"),
                            rs.getString("medicine_name"),
                            rs.getInt("quantity"),
                            rs.getDouble("price"),
                            rs.getDouble("subtotal")
                    ));
                }
            }

        } catch (SQLException e) {
            System.err.println("Gagal mengambil item transaksi: " + e.getMessage());
            e.printStackTrace();
        }
        return items;
    }

    public double getTotalSalesToday() {
        String sql = "SELECT COALESCE(SUM(total_amount), 0) FROM transactions " +
                     "WHERE DATE(transaction_date) = DATE('now','localtime')";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getDouble(1);
            }

        } catch (SQLException e) {
            System.err.println("Gagal menghitung total penjualan hari ini: " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }

    public int getTransactionCountToday() {
        String sql = "SELECT COUNT(*) FROM transactions " +
                     "WHERE DATE(transaction_date) = DATE('now','localtime')";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            System.err.println("Gagal menghitung jumlah transaksi hari ini: " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }

    public String generateInvoiceNumber(String branchCode) {
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String sql = "SELECT COUNT(*) FROM transactions " +
                     "WHERE DATE(transaction_date) = DATE('now','localtime')";
        int sequence = 1;

        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                sequence = rs.getInt(1) + 1;
            }

        } catch (SQLException e) {
            System.err.println("Gagal generate nomor invoice: " + e.getMessage());
            e.printStackTrace();
        }

        String prefix = (branchCode != null && !branchCode.isEmpty()) ? branchCode : "INV";
        return String.format("%s-%s-%04d", prefix, today, sequence);
    }

    public List<Object[]> getTopSellingMedicines(String startDate, String endDate, int limit) {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT ti.medicine_name, SUM(ti.quantity) AS total_qty, " +
                     "SUM(ti.subtotal) AS total_revenue " +
                     "FROM transaction_items ti " +
                     "JOIN transactions t ON ti.transaction_id = t.id " +
                     "WHERE DATE(t.transaction_date) BETWEEN ? AND ? " +
                     "GROUP BY ti.medicine_name " +
                     "ORDER BY total_qty DESC LIMIT ?";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, startDate);
            ps.setString(2, endDate);
            ps.setInt(3, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{
                            rs.getString("medicine_name"),
                            rs.getInt("total_qty"),
                            rs.getDouble("total_revenue")
                    });
                }
            }

        } catch (SQLException e) {
            System.err.println("Gagal mengambil obat terlaris: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    private Transaction mapTransactionRow(ResultSet rs) throws SQLException {
        Transaction tx = new Transaction();
        tx.setId(rs.getInt("id"));
        tx.setInvoiceNumber(rs.getString("invoice_number"));
        tx.setUserId(rs.getInt("user_id"));
        tx.setUserName(rs.getString("user_name"));
        tx.setTotalAmount(rs.getDouble("total_amount"));
        tx.setDiscountAmount(rs.getDouble("discount_amount"));
        tx.setPaymentAmount(rs.getDouble("payment_amount"));
        tx.setChangeAmount(rs.getDouble("change_amount"));
        tx.setPaymentMethod(rs.getString("payment_method"));
        tx.setTransactionDate(rs.getString("transaction_date"));
        return tx;
    }
}
