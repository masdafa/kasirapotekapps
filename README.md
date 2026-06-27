# Kasir Apotek Apps

Aplikasi kasir dan manajemen inventory obat/alat kesehatan berbasis Java Desktop (Swing + SQLite).

## Fitur Utama

- **Dashboard** – Ringkasan penjualan harian, stok rendah, dan kadaluarsa
- **Data Obat** – CRUD obat + Stok Opname / Penyesuaian Stok
- **Transaksi (Kasir)** – Penjualan dengan diskon (Rp / %), warna peringatan kadaluarsa, cetak struk
- **Riwayat** – Histori transaksi per cabang
- **Laporan** – Laporan penjualan harian/bulanan
- **Monitor Kadaluarsa** – Tabel obat hampir/sudah expired dengan filter & export CSV
- **Pembelian** – Purchase Order ke supplier + manajemen supplier
- **Kelola User** – Manajemen user (Admin only)

## Akun Default

| Role  | Username   | Password  |
|-------|------------|-----------|
| Admin | `admin`    | `admin123` |
| Kasir | `kasirpba` | `pba123`   |
| Kasir | `kasirmyb` | `myb123`   |

## Cara Menjalankan

### Prasyarat
- Java 17+
- Maven 3.6+

### Build & Run

```bash
# Build fat JAR
mvn package -DskipTests

# Jalankan
java -jar target/kasir-apotek-1.0.0-all.jar
```

## Teknologi

- **Language**: Java 17
- **UI**: Swing + FlatLaf (dark theme)
- **Database**: SQLite (via sqlite-jdbc)
- **Build**: Apache Maven (shade plugin untuk fat JAR)

## Struktur Project

```
src/
  main/
    java/com/kasirapotek/
      dao/          # DatabaseHelper, DAO classes
      model/        # Entity classes (Medicine, Transaction, ...)
      service/      # Business logic
      ui/           # MainFrame, LoginFrame
        panel/      # DashboardPanel, TransactionPanel, ...
    resources/
      icons/        # SVG icons (white fill)
```
