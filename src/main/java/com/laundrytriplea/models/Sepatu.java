package com.laundrytriplea.models;

public class Sepatu {
    private int idSepatu;
    private int idPelanggan;
    private String jenisSepatu;
    private String warnaSepatu;
    private int ukuranSepatu;

    public Sepatu(int idSepatu, int idPelanggan, String jenisSepatu, String warnaSepatu, int ukuranSepatu) {
        this.idSepatu = idSepatu;
        this.idPelanggan = idPelanggan;
        this.jenisSepatu = jenisSepatu;
        this.warnaSepatu = warnaSepatu;
        this.ukuranSepatu = ukuranSepatu;
    }

    // Constructor untuk menampung data Sepatu yang belum terisi detail (dari Order Entry)
    public Sepatu(int idSepatu) {
        this.idSepatu = idSepatu;
    }

    // --- Getter dan Setter ---
    public int getIdSepatu() { return idSepatu; }
    public void setIdSepatu(int idSepatu) { this.idSepatu = idSepatu; }

    public int getIdPelanggan() { return idPelanggan; }
    public void setIdPelanggan(int idPelanggan) { this.idPelanggan = idPelanggan; }

    public String getJenisSepatu() { return jenisSepatu; }
    public void setJenisSepatu(String jenisSepatu) { this.jenisSepatu = jenisSepatu; }

    public String getWarnaSepatu() { return warnaSepatu; }
    public void setWarnaSepatu(String warnaSepatu) { this.warnaSepatu = warnaSepatu; }

    public int getUkuranSepatu() { return ukuranSepatu; }
    public void setUkuranSepatu(int ukuranSepatu) { this.ukuranSepatu = ukuranSepatu; }
}