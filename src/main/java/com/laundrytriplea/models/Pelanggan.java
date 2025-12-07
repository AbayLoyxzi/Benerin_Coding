package com.laundrytriplea.models;

public class Pelanggan {
    // Visibility Private (Encapsulation)
    private int idPelanggan;
    private String namaPelanggan;
    private String noTelp;

    // Constructor untuk data yang sudah ada di DB
    public Pelanggan(int idPelanggan, String namaPelanggan, String noTelp) {
        this.idPelanggan = idPelanggan;
        this.namaPelanggan = namaPelanggan;
        this.noTelp = noTelp;
    }
    
    // Constructor untuk data baru (sebelum di-insert)
    public Pelanggan(String namaPelanggan, String noTelp) {
        this.namaPelanggan = namaPelanggan;
        this.noTelp = noTelp;
    }

    // --- Getter dan Setter ---
    public int getIdPelanggan() { return idPelanggan; }
    public void setIdPelanggan(int idPelanggan) { this.idPelanggan = idPelanggan; }

    public String getNamaPelanggan() { return namaPelanggan; }
    public void setNamaPelanggan(String namaPelanggan) { this.namaPelanggan = namaPelanggan; }

    public String getNoTelp() { return noTelp; }
    public void setNoTelp(String noTelp) { this.noTelp = noTelp; }
}