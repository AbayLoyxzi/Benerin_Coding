package com.laundrytriplea.models;

public class Kasir extends Karyawan {

    // Constructor memanggil constructor Superclass
    public Kasir(int idUser, String username) {
        super(idUser, username, "Kasir");
    }

    // Method Overriding (Konsep Polymorphism Dinamis)
    @Override
    public String getRoleTitle() {
        return "KASIR";
    }
}