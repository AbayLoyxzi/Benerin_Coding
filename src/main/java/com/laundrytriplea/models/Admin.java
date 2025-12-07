package com.laundrytriplea.models;

public class Admin extends Karyawan {

    // Constructor memanggil constructor Superclass
    public Admin(int idUser, String username) {
        // super() digunakan untuk memanggil constructor Parent Class [cite: 2585]
        super(idUser, username, "Admin");
    }

    // Method Overriding (Konsep Polymorphism Dinamis)
    @Override
    public String getRoleTitle() {
        return "ADMIN";
    }
}