package com.laundrytriplea.controllers.admin;

import com.laundrytriplea.controllers.BaseController;
import com.laundrytriplea.models.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

public class AdminDashboardController extends BaseController {

    @FXML private Label welcomeText;
    @FXML private Button manajemenButton; // Sudah ada di BaseController, di-override di sini

    @FXML
    public void initialize() {
        // Mengisi teks sambutan dengan nama Admin dari sesi
        String username = SessionManager.getCurrentUsername();
        welcomeText.setText("Selamat Datang, " + username + "!");
        
        // Memastikan tombol dashboard terpilih secara default
        dashboardButton.getStyleClass().add("sidebar-menu-item:selected");
        manajemenButton.getStyleClass().remove("sidebar-menu-item:selected"); // Menghapus jika ada
    }

    @FXML
    @Override
    public void showManajemen() {
        loadScene("/fxml/admin/ManagementDashboard.fxml");
    }
    
    // Admin tidak memiliki halaman Order Entry, jadi method ini kosong atau diwariskan dari BaseController.
}