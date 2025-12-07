package com.laundrytriplea.models;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LaporanModel {
    private final DatabaseConnection dbConnection;

    public LaporanModel(DatabaseConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    /** Menghitung total omzet dari semua transaksi final (F4) */
    public int calculateTotalRevenue() throws SQLException {
        int totalRevenue = 0;
        // Query diubah: 'order' -> 'transaksi'
        String query = "SELECT SUM(totalBiaya) FROM `transaksi` WHERE totalBiaya > 0";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                totalRevenue = rs.getInt(1);
            }
        }
        return totalRevenue;
    }
    
    /** Mengambil semua transaksi final untuk TableView (F4) */
    public List<Order> getAllFinalOrders() throws SQLException {
        List<Order> orderList = new ArrayList<>();
        // Query diubah: 'order' -> 'transaksi'
        String query = "SELECT T1.idOrder, T2.namaPelanggan, T3.username as kasirUsername, T1.tglMasuk, T1.totalBiaya, T1.metodePembayaran " +
                       "FROM `transaksi` T1 " +
                       "JOIN pelanggan T2 ON T1.idPelanggan = T2.idPelanggan " +
                       "JOIN user T3 ON T1.idUser = T3.idUser " +
                       "WHERE T1.totalBiaya > 0 " + 
                       "ORDER BY T1.tglMasuk DESC";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                orderList.add(new Order(
                    rs.getInt("idOrder"),
                    rs.getString("namaPelanggan"),
                    rs.getString("kasirUsername"),
                    rs.getDate("tglMasuk").toLocalDate(),
                    rs.getInt("totalBiaya"),
                    rs.getString("metodePembayaran")
                ));
            }
        }
        return orderList;
    }
}