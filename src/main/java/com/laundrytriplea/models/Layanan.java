package com.laundrytriplea.models;

public class Layanan {
    private int idLayanan;
    private String namaLayanan;
    private int harga;

    public Layanan(int idLayanan, String namaLayanan, int harga) {
        this.idLayanan = idLayanan;
        this.namaLayanan = namaLayanan;
        this.harga = harga;
    }

    // --- Getter ---
    public int getIdLayanan() { return idLayanan; }
    public String getNamaLayanan() { return namaLayanan; }
    public int getHarga() { return harga; }

    // Override toString untuk ComboBox
    @Override
    public String toString() {
        return namaLayanan + " (Rp" + harga + ")";
    }
}