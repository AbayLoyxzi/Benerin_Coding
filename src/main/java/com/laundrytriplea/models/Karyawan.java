package com.laundrytriplea.models;

// Superclass/Parent Class untuk Admin dan Kasir (Konsep Inheritance)
public class Karyawan {
    // Protected Visibility agar dapat diakses oleh Subclass (Admin/Kasir) [cite: 2284, 2542]
    protected int idUser;
    protected String username;
    protected String role;

    // Constructor Parameterized
    public Karyawan(int idUser, String username, String role) {
        this.idUser = idUser;
        this.username = username;
        this.role = role;
    }

    // Method yang akan di-Override oleh Subclass (Contoh Polymorphism Dinamis)
    public String getRoleTitle() {
        return "Karyawan Umum";
    }
    
    // Getter
    public int getIdUser() { return idUser; }
    public String getUsername() { return username; }
    public String getRole() { return role; }

    // Metode untuk tampilan informasi (bisa di-override)
    public void getInfo() {
        System.out.println("ID Karyawan: " + this.idUser + ", Role: " + this.role);
    }
}