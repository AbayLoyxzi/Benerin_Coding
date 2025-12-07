package com.laundrytriplea.controllers;

import com.laundrytriplea.models.SessionManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Superclass untuk semua Controller dengan Sidebar.
 * Mengimplementasikan konsep Inheritance dalam arsitektur Controller.
 */
public abstract class BaseController {

    @FXML protected VBox sidebar;
    @FXML protected Button dashboardButton;
    @FXML protected Button orderButton;
    @FXML protected Button manajemenButton;

    @FXML
    public void initialize() {
        // Membersihkan selection class saat inisialisasi
        if (dashboardButton != null) dashboardButton.getStyleClass().remove("sidebar-menu-item:selected");
        if (orderButton != null) orderButton.getStyleClass().remove("sidebar-menu-item:selected");
        if (manajemenButton != null) manajemenButton.getStyleClass().remove("sidebar-menu-item:selected");
    }

    /** Navigasi ke Dashboard sesuai Role */
    @FXML
    public void showDashboard(ActionEvent event) {
        String role = SessionManager.getCurrentUserRole();
        String fxmlFile = role.equals("Admin") ? "/fxml/admin/AdminDashboard.fxml" : "/fxml/kasir/KasirDashboard.fxml";
        loadScene(fxmlFile, event);
    }

    /** Navigasi ke Order Entry (Khusus Kasir) - Dapat di Override */
    @FXML
    public void showOrderEntry() {
        // Default implementation untuk Kasir
        if ("Kasir".equals(SessionManager.getCurrentUserRole())) {
            loadScene("/fxml/kasir/OrderEntry.fxml");
        }
    }
    
    /** Navigasi ke Manajemen (Khusus Admin) - Dapat di Override */
    @FXML
    public void showManajemen() {
        // Default implementation untuk Admin
        if ("Admin".equals(SessionManager.getCurrentUserRole())) {
            loadScene("/fxml/admin/ManagementDashboard.fxml");
        }
    }
    
    // --- Metode Utility ---
    
    protected void loadScene(String fxmlFile) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
            // Mengambil stage dari tombol yang terakhir diklik (misalnya orderButton)
            Stage stage;
            if (dashboardButton != null) stage = (Stage) dashboardButton.getScene().getWindow();
            else if (orderButton != null) stage = (Stage) orderButton.getScene().getWindow();
            else stage = (Stage) manajemenButton.getScene().getWindow();

            stage.setScene(new Scene(loader.load()));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Gagal memuat halaman: " + fxmlFile);
        }
    }

    protected void loadScene(String fxmlFile, ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(loader.load()));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Gagal memuat halaman: " + fxmlFile);
        }
    }
}