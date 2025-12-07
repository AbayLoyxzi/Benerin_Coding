package com.laundrytriplea.models;

// Kelas statis untuk menyimpan status login dan data transaksi sementara
public class SessionManager {
    // Visibility Private static untuk menjaga data sesi (enkapsulasi)
    private static int currentUserId = -1;
    private static String currentUsername = null;
    private static String currentUserRole = null;
    private static int tempIdOrder = -1;
    private static int tempIdPelanggan = -1;
    private static int tempJumlahSepatu = 0;

    public static void login(int id, String username, String role) {
        currentUserId = id;
        currentUsername = username;
        currentUserRole = role;
    }

    public static void logout() {
        currentUserId = -1;
        currentUsername = null;
        currentUserRole = null;
        tempIdOrder = -1;
        tempIdPelanggan = -1;
        tempJumlahSepatu = 0;
    }

    public static boolean isUserLoggedIn() {
        return currentUserId != -1;
    }

    // Getter untuk data sesi
    public static int getCurrentUserId() { return currentUserId; }
    public static String getCurrentUsername() { return currentUsername; }
    public static String getCurrentUserRole() { return currentUserRole; }

    // Setter/Getter untuk data transaksi sementara (antara Order Entry dan Detail Order)
    public static void setTempOrderData(int idOrder, int idPelanggan, int jumlahSepatu) {
        tempIdOrder = idOrder;
        tempIdPelanggan = idPelanggan;
        tempJumlahSepatu = jumlahSepatu;
    }
    
    public static int getTempIdOrder() { return tempIdOrder; }
    public static int getTempIdPelanggan() { return tempIdPelanggan; }
    public static int getTempJumlahSepatu() { return tempJumlahSepatu; }
}