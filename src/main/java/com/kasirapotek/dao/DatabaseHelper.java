package com.kasirapotek.dao;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;

public class DatabaseHelper {

    private static final String DB_URL = "jdbc:sqlite:apotek.db";
    private static DatabaseHelper instance;

    private DatabaseHelper() {
    }

    public static synchronized DatabaseHelper getInstance() {
        if (instance == null) {
            instance = new DatabaseHelper();
        }
        return instance;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    public void initDatabase() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            String schema = loadSchema();
            String[] statements = schema.split(";");
            for (String sql : statements) {
                String trimmed = sql.trim();
                if (!trimmed.isEmpty()) {
                    stmt.execute(trimmed);
                }
            }

            // Migration: add discount_amount column if not exists
            migrateDiscountColumn(conn);

            seedDefaultAdmin(conn);
            seedDefaultMedicines(conn);

        } catch (SQLException e) {
            System.err.println("Gagal menginisialisasi database: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void migrateDiscountColumn(Connection conn) {
        // Check if column already exists
        try (ResultSet rs = conn.getMetaData().getColumns(null, null, "transactions", "discount_amount")) {
            if (!rs.next()) {
                // Column doesn't exist, add it
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute("ALTER TABLE transactions ADD COLUMN discount_amount REAL NOT NULL DEFAULT 0");
                    System.out.println("Migration: added discount_amount column to transactions.");
                }
            }
        } catch (SQLException e) {
            System.err.println("Migration check failed: " + e.getMessage());
        }
    }

    private String loadSchema() {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("db/schema.sql")) {
            if (is == null) {
                throw new RuntimeException("File schema.sql tidak ditemukan di resources/db/");
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                return reader.lines().collect(Collectors.joining("\n"));
            }
        } catch (Exception e) {
            throw new RuntimeException("Gagal membaca schema.sql: " + e.getMessage(), e);
        }
    }

    private void seedDefaultAdmin(Connection conn) {
        String countSql = "SELECT COUNT(*) FROM users";
        try (PreparedStatement ps = conn.prepareStatement(countSql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next() && rs.getInt(1) == 0) {
                String insertSql = "INSERT INTO users (username, password, full_name, role, branch_code) VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement insertPs = conn.prepareStatement(insertSql)) {
                    // Admin (ALL)
                    insertPs.setString(1, "admin");
                    insertPs.setString(2, hashPassword("admin123"));
                    insertPs.setString(3, "Administrator");
                    insertPs.setString(4, "ADMIN");
                    insertPs.setString(5, "ALL");
                    insertPs.addBatch();

                    // Kasir Cabang 1 (PBA)
                    insertPs.setString(1, "kasirpba");
                    insertPs.setString(2, hashPassword("pba123"));
                    insertPs.setString(3, "Kasir PBA");
                    insertPs.setString(4, "KASIR");
                    insertPs.setString(5, "PBA");
                    insertPs.addBatch();

                    // Kasir Cabang 2 (MYB)
                    insertPs.setString(1, "kasirmyb");
                    insertPs.setString(2, hashPassword("myb123"));
                    insertPs.setString(3, "Kasir MYB");
                    insertPs.setString(4, "KASIR");
                    insertPs.setString(5, "MYB");
                    insertPs.addBatch();

                    insertPs.executeBatch();
                    System.out.println("Default users created: admin, kasirpba, kasirmyb");
                }
            }

        } catch (SQLException e) {
            System.err.println("Gagal membuat user admin default: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void seedDefaultMedicines(Connection conn) {
        String countSql = "SELECT COUNT(*) FROM medicines";
        try (PreparedStatement ps = conn.prepareStatement(countSql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next() && rs.getInt(1) == 0) {
                String insertSql = "INSERT INTO medicines (code, name, category, purchase_price, selling_price, stock, unit, expiry_date, description) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement insertPs = conn.prepareStatement(insertSql)) {
                    Object[][] meds = {
                        {"OBT-001", "Paracetamol 500mg", "Obat Bebas", 2000, 3500, 150, "strip", "2028-12-31", "Obat penurun panas dan pereda nyeri"},
                        {"OBT-002", "Amoxicillin 500mg", "Obat Keras", 4000, 6000, 100, "strip", "2027-10-15", "Antibiotik (harus dengan resep dokter)"},
                        {"OBT-003", "Vitamin C 1000mg", "Vitamin", 15000, 20000, 50, "botol", "2026-05-20", "Suplemen vitamin C untuk daya tahan tubuh"},
                        {"OBT-004", "Antasida Doen", "Obat Bebas", 3000, 5000, 200, "strip", "2029-01-10", "Obat maag dan asam lambung"},
                        {"OBT-005", "Promag", "Obat Bebas", 6000, 8500, 120, "strip", "2028-08-08", "Obat sakit maag"},
                        {"OBT-006", "Bodrex", "Obat Bebas", 3500, 5000, 80, "strip", "2027-11-11", "Obat sakit kepala"},
                        {"OBT-007", "Tolak Angin Cair", "Obat Herbal", 2500, 4000, 300, "sachet", "2026-09-30", "Obat masuk angin herbal"},
                        {"OBT-008", "Betadine 15ml", "Alat Kesehatan", 10000, 14000, 45, "botol", "2028-02-28", "Obat luka luar"},
                        {"OBT-009", "Minyak Kayu Putih 60ml", "Obat Herbal", 18000, 24000, 60, "botol", "2029-12-31", "Minyak gosok"},
                        {"OBT-010", "Hansaplast", "Alat Kesehatan", 4000, 6000, 500, "pcs", "2030-01-01", "Plester luka"},
                        {"OBT-011", "Sanmol Syrup 60ml", "Obat Bebas", 12000, 16000, 40, "botol", "2027-05-15", "Obat penurun panas anak"},
                        {"OBT-012", "Decolgen", "Obat Bebas", 2500, 3500, 100, "strip", "2028-01-01", "Obat flu dan batuk"},
                        {"OBT-013", "Panadol Extra", "Obat Bebas", 8000, 12000, 80, "strip", "2027-12-12", "Pereda nyeri ekstra kuat"},
                        {"OBT-014", "Diatabs", "Obat Keras", 5000, 7500, 60, "strip", "2026-11-11", "Obat diare"},
                        {"OBT-015", "Oskadon", "Obat Bebas", 2000, 3000, 120, "strip", "2028-10-10", "Obat sakit kepala dan otot"},
                        {"OBT-016", "Sangobion", "Vitamin", 15000, 22000, 50, "strip", "2029-02-20", "Suplemen penambah darah"},
                        {"OBT-017", "Imboost Force", "Vitamin", 35000, 45000, 30, "strip", "2028-06-30", "Suplemen sistem imun tubuh"},
                        {"OBT-018", "Mylanta Sirup", "Obat Bebas", 20000, 28000, 40, "botol", "2027-04-10", "Obat maag cair"},
                        {"OBT-019", "Cefadroxil 500mg", "Obat Keras", 8000, 15000, 100, "strip", "2026-08-15", "Antibiotik"},
                        {"OBT-020", "OBH Combi Plus", "Obat Bebas", 15000, 21000, 45, "botol", "2027-09-09", "Obat batuk berdahak dan flu"}
                    };
                    for (Object[] m : meds) {
                        insertPs.setString(1, (String) m[0]);
                        insertPs.setString(2, (String) m[1]);
                        insertPs.setString(3, (String) m[2]);
                        insertPs.setDouble(4, ((Number) m[3]).doubleValue());
                        insertPs.setDouble(5, ((Number) m[4]).doubleValue());
                        insertPs.setInt(6, (Integer) m[5]);
                        insertPs.setString(7, (String) m[6]);
                        insertPs.setString(8, (String) m[7]);
                        insertPs.setString(9, (String) m[8]);
                        insertPs.addBatch();
                    }
                    insertPs.executeBatch();
                    System.out.println("Default medicines seeded.");
                }
            }
        } catch (SQLException e) {
            System.err.println("Gagal membuat data obat default: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm tidak tersedia", e);
        }
    }
}
