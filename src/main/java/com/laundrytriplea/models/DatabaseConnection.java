package com.laundrytriplea.models;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.mindrot.jbcrypt.BCrypt;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement; // Import Statement diperlukan untuk add foreign keys

// Modifikasi dari panduan setup untuk DB 'laundry_triple_a'
public class DatabaseConnection {
    private static final String DB_NAME = "laundry_triple_a";
    private final HikariDataSource dataSource;

    public DatabaseConnection() throws SQLException {
        createDatabaseIfNotExists(DB_NAME); // Pastikan DB ada
        
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:mysql://localhost:3306/" + DB_NAME);
        config.setUsername("root");
        config.setPassword(""); 
        
        // Konfigurasi HikariCP 
        config.addDataSourceProperty("cachePrepStmts", "true");
        config.setMaximumPoolSize(20);

        this.dataSource = new HikariDataSource(config);

        // Setelah koneksi ke DB spesifik terbentuk, cek dan isi data dasar
        try (Connection conn = getConnection()) {
            setupTablesAndData(conn); 
        }
    }

    // Dapatkan koneksi dari pool HikariCP
    public Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    // Tutup koneksi pool
    public void close() {
        if (dataSource != null) {
            dataSource.close();
        }
    }

    // Metode untuk membuat DB jika belum ada
    private void createDatabaseIfNotExists(String dbName) throws SQLException {
        String sql = "CREATE DATABASE IF NOT EXISTS " + dbName;
        // Koneksi ke MySQL tanpa DB spesifik
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/", "root", "");
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.executeUpdate();
            System.out.println("Database '" + dbName + "' siap.");
        }
    }

    // Setup tabel dan data awal (Sesuai SQL Dump Anda)
    private void setupTablesAndData(Connection connection) throws SQLException {
        // 1. Buat Tabel USER (Jika belum ada)
        String createUserTable = "CREATE TABLE IF NOT EXISTS user (" +
                "idUser INT AUTO_INCREMENT PRIMARY KEY, " +
                "username VARCHAR(100) NOT NULL UNIQUE, " +
                "password VARCHAR(255) NOT NULL, " +
                "role ENUM('Admin','Kasir') NOT NULL)";
        
        // 2. Buat Tabel LAYANAN (Jika belum ada)
        String createLayananTable = "CREATE TABLE IF NOT EXISTS layanan (" +
                "idLayanan INT AUTO_INCREMENT PRIMARY KEY, " +
                "namaLayanan ENUM('Reguler','Express') NOT NULL UNIQUE, " +
                "harga INT NOT NULL)";

        // 3. Create Tabel Pelanggan
        String createPelangganTable = "CREATE TABLE IF NOT EXISTS pelanggan (" +
                "idPelanggan INT AUTO_INCREMENT PRIMARY KEY, " +
                "namaPelanggan VARCHAR(150) NOT NULL, " +
                "noTelp VARCHAR(20) DEFAULT NULL)";

        // 4. Create Tabel TRANSAKSI (mengganti 'order' untuk menghindari SQL keyword error)
        String createTransaksiTable = "CREATE TABLE IF NOT EXISTS transaksi (" + 
                "idOrder INT AUTO_INCREMENT PRIMARY KEY, " +
                "idPelanggan INT NOT NULL, " +
                "idUser INT NOT NULL, " +
                "tglMasuk DATE NOT NULL, " +
                "tglSelesai DATE DEFAULT NULL, " +
                "totalBiaya INT DEFAULT NULL, " +
                "metodePembayaran ENUM('Cash','Transfer') DEFAULT NULL)";
        
        // 5. Create Tabel Sepatu
        String createSepatuTable = "CREATE TABLE IF NOT EXISTS sepatu (" +
                "idSepatu INT AUTO_INCREMENT PRIMARY KEY, " +
                "idPelanggan INT NOT NULL, " +
                "jenisSepatu VARCHAR(100) DEFAULT NULL, " +
                "warnaSepatu VARCHAR(50) DEFAULT NULL, " +
                "ukuranSepatu INT DEFAULT NULL)";
                
        // 6. Create Tabel Detail Order
        String createDetailOrderTable = "CREATE TABLE IF NOT EXISTS detailorder (" +
                "idOrder INT NOT NULL, " +
                "idSepatu INT NOT NULL, " +
                "idLayanan INT NOT NULL, " +
                "hargaSatuan INT NOT NULL, " +
                "PRIMARY KEY (idOrder, idSepatu))";

        // 7. Definisi Foreign Keys (yang harus dijalankan setelah tabel-tabel utama dibuat)
        // Kita hanya perlu menambahkan foreign key yang melibatkan 'transaksi' (ex-'order')
        String alterDetailOrderFK = "ALTER TABLE detailorder " +
                                    "ADD CONSTRAINT fk_detail_order FOREIGN KEY (idOrder) REFERENCES transaksi(idOrder)";
        String alterTransaksiFKUser = "ALTER TABLE transaksi " +
                                      "ADD CONSTRAINT fk_transaksi_user FOREIGN KEY (idUser) REFERENCES user(idUser)";
        String alterTransaksiFKPelanggan = "ALTER TABLE transaksi " +
                                           "ADD CONSTRAINT fk_transaksi_pelanggan FOREIGN KEY (idPelanggan) REFERENCES pelanggan(idPelanggan)";
        String alterSepatuFKPelanggan = "ALTER TABLE sepatu " +
                                        "ADD CONSTRAINT fk_sepatu_pelanggan FOREIGN KEY (idPelanggan) REFERENCES pelanggan(idPelanggan)";

        // Proses Pembuatan Tabel
        try (PreparedStatement stmt1 = connection.prepareStatement(createUserTable);
             PreparedStatement stmt2 = connection.prepareStatement(createLayananTable);
             PreparedStatement stmt3 = connection.prepareStatement(createPelangganTable);
             PreparedStatement stmt4 = connection.prepareStatement(createTransaksiTable); // Ganti nama variabel
             PreparedStatement stmt5 = connection.prepareStatement(createSepatuTable);
             PreparedStatement stmt6 = connection.prepareStatement(createDetailOrderTable);
             Statement stmtAlter = connection.createStatement()) { // Gunakan Statement untuk ALTER TABLE

            stmt1.executeUpdate();
            stmt2.executeUpdate();
            stmt3.executeUpdate();
            stmt4.executeUpdate(); // Membuat tabel transaksi
            stmt5.executeUpdate();
            stmt6.executeUpdate();
            
            // Eksekusi ALTER TABLE (Foreign Keys)
            // Hanya eksekusi jika tabel mungkin baru dibuat atau jika FK belum ada
            // Dalam MariaDB/MySQL, ALTER TABLE yang menciptakan FK yang sudah ada akan error
            try { stmtAlter.executeUpdate(alterDetailOrderFK); } catch (SQLException ignored) {}
            try { stmtAlter.executeUpdate(alterTransaksiFKUser); } catch (SQLException ignored) {}
            try { stmtAlter.executeUpdate(alterTransaksiFKPelanggan); } catch (SQLException ignored) {}
            try { stmtAlter.executeUpdate(alterSepatuFKPelanggan); } catch (SQLException ignored) {}
            
            // Isi Data Dummy Layanan (Reguler: 30000, Express: 60000 - Sesuai instruksi)
            insertLayanan(connection, "Reguler", 30000);
            insertLayanan(connection, "Express", 60000); 

            // Isi Data Dummy User (Password: 'rahasia123')
            insertUser(connection, "Achmad", "rahasia123", "Kasir"); 
            insertUser(connection, "Abay", "rahasia123", "Admin"); 
            insertUser(connection, "Aman", "rahasia123", "Kasir"); 

            System.out.println("Tabel dan Data Awal siap.");
        }
    }
    
    // Metode Helper untuk Insert Layanan (mencegah duplikasi)
    private void insertLayanan(Connection connection, String nama, int harga) throws SQLException {
        String query = "INSERT IGNORE INTO layanan (namaLayanan, harga) VALUES (?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, nama);
            stmt.setInt(2, harga);
            stmt.executeUpdate();
        }
    }
    
    // Metode Helper untuk Insert User (mencegah duplikasi)
    private void insertUser(Connection connection, String username, String plainPassword, String role) throws SQLException {
        String checkQuery = "SELECT COUNT(*) FROM user WHERE username = ?";
        try (PreparedStatement checkStmt = connection.prepareStatement(checkQuery)) {
            checkStmt.setString(1, username);
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    return; // User sudah ada
                }
            }
        }
        
        String hashedPassword = BCrypt.hashpw(plainPassword, BCrypt.gensalt());
        String insertQuery = "INSERT INTO user (username, password, role) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(insertQuery)) {
            stmt.setString(1, username);
            stmt.setString(2, hashedPassword);
            stmt.setString(3, role);
            stmt.executeUpdate();
        }
    }
}