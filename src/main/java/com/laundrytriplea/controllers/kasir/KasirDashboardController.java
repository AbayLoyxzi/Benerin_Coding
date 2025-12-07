package com.laundrytriplea.controllers.kasir;

import com.laundrytriplea.controllers.BaseController;
import com.laundrytriplea.models.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class KasirDashboardController extends BaseController {

    @FXML private Label welcomeText;

    @FXML
    public void initialize() {
        super.initialize(); // Inisialisasi sidebar dari BaseController
        
        // Mengisi teks sambutan dengan nama Kasir dari sesi
        String username = SessionManager.getCurrentUsername();
        welcomeText.setText("Selamat Datang, " + username + "!");
        
        // Memastikan tombol dashboard terpilih secara default
        dashboardButton.getStyleClass().add("sidebar-menu-item:selected");
        orderButton.getStyleClass().remove("sidebar-menu-item:selected");
    }

    @FXML
    @Override
    public void showOrderEntry() {
        loadScene("/fxml/kasir/OrderEntry.fxml");
    }
    
    // Admin tidak memiliki halaman Manajemen, jadi method ini kosong atau diwariskan dari BaseController.
}