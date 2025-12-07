package com.laundrytriplea.models;

import java.time.LocalDate;

// Merepresentasikan satu baris data dari tabel 'transaksi' (ex-'order')
public class Order {
    private int idOrder;
    private String namaPelanggan; // Dari JOIN pelanggan
    private String kasirUsername; // Dari JOIN user
    private LocalDate tglMasuk;
    private int totalBiaya;
    private String metodePembayaran;

    // Constructor untuk Laporan (F4)
    public Order(int idOrder, String namaPelanggan, String kasirUsername, LocalDate tglMasuk, int totalBiaya, String metodePembayaran) {
        this.idOrder = idOrder;
        this.namaPelanggan = namaPelanggan;
        this.kasirUsername = kasirUsername;
        this.tglMasuk = tglMasuk;
        this.totalBiaya = totalBiaya;
        this.metodePembayaran = metodePembayaran;
    }

    // --- Getter (Untuk TableView di Manajemen Admin) ---
    public int getIdOrder() { return idOrder; }
    public String getNamaPelanggan() { return namaPelanggan; }
    public String getKasirUsername() { return kasirUsername; }
    public LocalDate getTglMasuk() { return tglMasuk; }
    public int getTotalBiaya() { return totalBiaya; }
    public String getMetodePembayaran() { return metodePembayaran; }
}