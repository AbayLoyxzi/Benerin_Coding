package com.laundrytriplea.models;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class OrderModel {
    private final DatabaseConnection dbConnection;

    public OrderModel(DatabaseConnection dbConnection) {
        this.dbConnection = dbConnection;
    }
    
    public static int hitungTotal(int jumlahSepatu) {
        final int HARGA_REGULER_DEFAULT = 30000;
        return jumlahSepatu * HARGA_REGULER_DEFAULT;
    }

    public static int hitungTotal(int jumlahSepatu, int hargaPerSepatu) {
        return jumlahSepatu * hargaPerSepatu;
    }

    /** Menyimpan data pelanggan dan transaksi awal (F2) - DIPERBAIKI DARI try-with-resources */
    public int[] createNewOrder(Pelanggan pelanggan, LocalDate tglMasuk, LocalDate tglSelesai, String metodePembayaran, int jumlahSepatu, int perkiraanBiaya) throws SQLException {
        int idPelangganBaru;
        int idOrderBaru;
        Connection conn = null; // ⬅️ Dideklarasikan di luar try

        try { 
            conn = dbConnection.getConnection(); // ⬅️ Diinisialisasi di dalam try
            conn.setAutoCommit(false); // Mulai Transaksi

            // 1. INSERT Pelanggan 
            String insertPelanggan = "INSERT INTO pelanggan (namaPelanggan, noTelp) VALUES (?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(insertPelanggan, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, pelanggan.getNamaPelanggan());
                stmt.setString(2, pelanggan.getNoTelp());
                stmt.executeUpdate();

                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        idPelangganBaru = rs.getInt(1);
                    } else {
                        throw new SQLException("Gagal mendapatkan ID Pelanggan baru.");
                    }
                }
            }

            // 2. INSERT Transaksi Awal (Tabel 'transaksi')
            String insertOrder = "INSERT INTO transaksi (idPelanggan, idUser, tglMasuk, tglSelesai, totalBiaya, metodePembayaran) VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(insertOrder, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setInt(1, idPelangganBaru);
                stmt.setInt(2, SessionManager.getCurrentUserId());
                stmt.setDate(3, Date.valueOf(tglMasuk));
                stmt.setDate(4, Date.valueOf(tglSelesai));
                stmt.setInt(5, perkiraanBiaya);
                stmt.setString(6, metodePembayaran);
                stmt.executeUpdate();

                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        idOrderBaru = rs.getInt(1);
                    } else {
                        throw new SQLException("Gagal mendapatkan ID Transaksi baru.");
                    }
                }
            }

            // 3. INSERT Sepatu Dummy 
            String insertSepatu = "INSERT INTO sepatu (idPelanggan) VALUES (?)";
            try (PreparedStatement stmt = conn.prepareStatement(insertSepatu, Statement.RETURN_GENERATED_KEYS)) {
                
                List<Integer> idsSepatu = new ArrayList<>();
                for (int i = 0; i < jumlahSepatu; i++) {
                    stmt.setInt(1, idPelangganBaru);
                    stmt.executeUpdate();
                    try (ResultSet rs = stmt.getGeneratedKeys()) {
                        if (rs.next()) {
                            idsSepatu.add(rs.getInt(1));
                        }
                    }
                }

                // 4. INSERT Detail Order Awal
                String insertDetailOrder = "INSERT INTO detailorder (idOrder, idSepatu, idLayanan, hargaSatuan) VALUES (?, ?, ?, ?)";
                try (PreparedStatement stmtDetail = conn.prepareStatement(insertDetailOrder)) {
                    for (int idSepatu : idsSepatu) {
                        stmtDetail.setInt(1, idOrderBaru);
                        stmtDetail.setInt(2, idSepatu);
                        stmtDetail.setInt(3, 1);
                        stmtDetail.setInt(4, 0);
                        stmtDetail.addBatch();
                    }
                    stmtDetail.executeBatch();
                }
            }
            
            conn.commit(); 
            return new int[]{idOrderBaru, idPelangganBaru};

        } catch (SQLException e) {
            System.err.println("Transaksi gagal: " + e.getMessage());
            if (conn != null) { 
                try { 
                    conn.rollback(); 
                } catch (SQLException ex) { 
                    ex.printStackTrace(); 
                }
            }
            throw e; 
        }
    }

    /** Mengambil daftar ID Sepatu yang terkait dengan transaksi ini */
    public List<Sepatu> getSepatuIdsByOrder(int idOrder) throws SQLException {
        List<Sepatu> sepatuList = new ArrayList<>();
        String query = "SELECT T1.idSepatu FROM detailorder T1 WHERE T1.idOrder = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, idOrder);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    sepatuList.add(new Sepatu(rs.getInt("idSepatu"))); 
                }
            }
        }
        return sepatuList;
    }

    /** Memperbarui detail sepatu dan total akhir transaksi (F3) */
    public void updateFinalOrder(int idOrder, List<Sepatu> detailSepatuList, int idLayananTerpilih, int hargaLayanan, int totalFinal) throws SQLException {
        Connection conn = null; // ⬅️ Dideklarasikan di luar try
        try { 
            conn = dbConnection.getConnection(); // ⬅️ Diinisialisasi di dalam try
            conn.setAutoCommit(false); 

            // 1. UPDATE DETAIL di tabel Sepatu & DetailOrder 
            String updateSepatu = "UPDATE sepatu SET jenisSepatu = ?, warnaSepatu = ?, ukuranSepatu = ? WHERE idSepatu = ?";
            String updateDetail = "UPDATE detailorder SET idLayanan = ?, hargaSatuan = ? WHERE idOrder = ? AND idSepatu = ?";
            
            try (PreparedStatement stmtSepatu = conn.prepareStatement(updateSepatu);
                 PreparedStatement stmtDetail = conn.prepareStatement(updateDetail)) {

                for (Sepatu s : detailSepatuList) {
                    stmtSepatu.setString(1, s.getJenisSepatu());
                    stmtSepatu.setString(2, s.getWarnaSepatu());
                    stmtSepatu.setInt(3, s.getUkuranSepatu());
                    stmtSepatu.setInt(4, s.getIdSepatu());
                    stmtSepatu.addBatch();

                    stmtDetail.setInt(1, idLayananTerpilih);
                    stmtDetail.setInt(2, hargaLayanan);
                    stmtDetail.setInt(3, idOrder);
                    stmtDetail.setInt(4, s.getIdSepatu());
                    stmtDetail.addBatch();
                }
                stmtSepatu.executeBatch();
                stmtDetail.executeBatch();
            }

            // 2. UPDATE Total Akhir di tabel Transaksi
            String updateTotal = "UPDATE transaksi SET totalBiaya = ? WHERE idOrder = ?";
            try (PreparedStatement stmt = conn.prepareStatement(updateTotal)) {
                stmt.setInt(1, totalFinal);
                stmt.setInt(2, idOrder);
                stmt.executeUpdate();
            }

            conn.commit(); 
        } catch (SQLException e) {
            System.err.println("Transaksi gagal: " + e.getMessage());
            if (conn != null) { 
                try { 
                    conn.rollback(); 
                } catch (SQLException ex) { 
                    ex.printStackTrace(); 
                }
            }
            throw e; 
        }
    }
    
    public List<Layanan> getAllLayanan() throws SQLException {
        List<Layanan> layananList = new ArrayList<>();
        String query = "SELECT idLayanan, namaLayanan, harga FROM layanan ORDER BY harga ASC";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                layananList.add(new Layanan(
                    rs.getInt("idLayanan"),
                    rs.getString("namaLayanan"),
                    rs.getInt("harga")
                ));
            }
        }
        return layananList;
    }
}