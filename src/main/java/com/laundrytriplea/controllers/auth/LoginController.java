package com.laundrytriplea.controllers.auth;

import com.laundrytriplea.models.DatabaseConnection;
import com.laundrytriplea.models.SessionManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.mindrot.jbcrypt.BCrypt;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Objects;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    private DatabaseConnection dbConnection;

    public LoginController() {
        try {
            // Inisialisasi koneksi database saat controller dibuat
            this.dbConnection = new DatabaseConnection();
        } catch (SQLException e) {
            System.err.println("Gagal terhubung ke database saat LoginController dibuat: " + e.getMessage());
            // Dalam aplikasi nyata, ini harus menampilkan pesan error fatal ke pengguna
        }
    }

    @FXML
    private void handleLogin(ActionEvent event) {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Username dan Password harus diisi.");
            return;
        }

        // Panggil Model/Logic untuk verifikasi
        if (verifyLogin(username, password)) {
            errorLabel.setText("");
            // Navigasi setelah Login berhasil
            loadDashboard(event);
        } else {
            errorLabel.setText("Username atau password salah.");
        }
    }

    /** Logika Verifikasi Login dan Sesi (menggunakan BCrypt) */
    private boolean verifyLogin(String username, String password) {
        String query = "SELECT idUser, password, role FROM user WHERE username = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String storedPasswordHash = rs.getString("password");
                    
                    // Verifikasi password menggunakan BCrypt
                    if (storedPasswordHash != null && BCrypt.checkpw(password, storedPasswordHash)) {
                        
                        // Login Berhasil: Set SessionManager
                        SessionManager.login(
                            rs.getInt("idUser"),
                            username,
                            rs.getString("role")
                        );
                        return true;
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            errorLabel.setText("Terjadi kesalahan koneksi database.");
        }
        return false;
    }
    
    /** Navigasi Dashboard berdasarkan Role (Konsep Polymorphism Dinamis) */
    private void loadDashboard(ActionEvent event) {
        String role = SessionManager.getCurrentUserRole();
        String fxmlFile;

        // Penentuan FXML berdasarkan Role (Konsep Polimorfisme di Controller)
        if (Objects.equals(role, "Admin")) {
            fxmlFile = "/fxml/admin/AdminDashboard.fxml";
        } else if (Objects.equals(role, "Kasir")) {
            fxmlFile = "/fxml/kasir/KasirDashboard.fxml";
        } else {
            errorLabel.setText("Role tidak valid. Kontak Administrator.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setTitle("Laundry Triple A - " + role + " Dashboard");
            stage.setScene(new Scene(loader.load()));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            errorLabel.setText("Gagal memuat halaman dashboard.");
        }
    }
}