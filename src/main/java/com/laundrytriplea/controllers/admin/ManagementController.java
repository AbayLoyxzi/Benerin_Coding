package com.laundrytriplea.controllers.admin;

import com.laundrytriplea.controllers.BaseController;
import com.laundrytriplea.models.DatabaseConnection;
import com.laundrytriplea.models.LaporanModel;
import com.laundrytriplea.models.Order;
import javafx.beans.property.SimpleStringProperty; // Import untuk cell value factory yang dimodifikasi
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task; // Import untuk concurrency (Task)
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldTableCell; // Import untuk formatting di TableColumn
import javafx.util.Callback;

import java.sql.SQLException;
import java.time.LocalDate;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Objects;

// --- PERBAIKAN 1: Hapus import scala.math.Ordered; ---

public class ManagementController extends BaseController {

    @FXML private Label totalRevenueLabel;
    @FXML private TableView<Order> transactionTable;
    @FXML private TableColumn<Order, Integer> idOrderCol;
    // --- PERBAIKAN 2: Ubah tipe generik dari <Ordered, String> menjadi <Order, String> ---
    @FXML private TableColumn<Order, String> pelangganCol; 
    @FXML private TableColumn<Order, String> kasirCol;
    @FXML private TableColumn<Order, LocalDate> tglMasukCol;
    
    // --- PERBAIKAN 3: Ubah tipe generik totalBiayaCol menjadi <Order, Integer> agar sesuai dengan data model ---
    @FXML private TableColumn<Order, Integer> totalBiayaCol; 
    
    @FXML private TableColumn<Order, String> metodePembayaranCol;
    
    private LaporanModel laporanModel;
    
    @FXML
    public void initialize() {
        super.initialize();
        if (manajemenButton != null) {
            manajemenButton.getStyleClass().add("sidebar-menu-item:selected");
        }

        try {
            // Inisialisasi LaporanModel
            this.laporanModel = new LaporanModel(new DatabaseConnection());
            
            setupTable();
            
            // --- PERBAIKAN 4: Panggil operasi database menggunakan Task untuk menghindari UI Freeze ---
            loadDataAsync(); 

        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Gagal inisialisasi ManagementController: " + e.getMessage());
            totalRevenueLabel.setText("Error DB");
            transactionTable.setPlaceholder(new Label("Gagal inisialisasi koneksi database."));
        }
    }

    private void setupTable() {
        idOrderCol.setCellValueFactory(new PropertyValueFactory<>("idOrder"));
        // --- PERBAIKAN 5: Set ValueFactory untuk kolom yang benar (pelangganCol) ---
        pelangganCol.setCellValueFactory(new PropertyValueFactory<>("namaPelanggan")); 
        
        kasirCol.setCellValueFactory(new PropertyValueFactory<>("kasirUsername"));
        tglMasukCol.setCellValueFactory(new PropertyValueFactory<>("tglMasuk"));
        metodePembayaranCol.setCellValueFactory(new PropertyValueFactory<>("metodePembayaran"));
        
        // --- PERBAIKAN 6: Menggunakan PropertyValueFactory untuk data Integer yang sebenarnya ---
        totalBiayaCol.setCellValueFactory(new PropertyValueFactory<>("totalBiaya")); 
        
        // --- PERBAIKAN 7: Menggunakan Cell Factory untuk formatting Rupiah (HANYA tampilan) ---
        NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

        totalBiayaCol.setCellFactory(column -> new TextFieldTableCell<Order, Integer>() {
            @Override
            public void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    // Format Integer menjadi string Rupiah saat ditampilkan
                    String formatted = formatRupiah.format(item).replace(",00", "");
                    setText(formatted);
                }
            }
        });
    }
    
    // --- METODE BARU: Menjalankan semua operasi DB secara asynchronous ---
    private void loadDataAsync() {
        Task<Void> task = new Task<>() {
            private int totalRevenue = 0;
            private ObservableList<Order> orderList;

            @Override
            protected Void call() throws Exception {
                // Operasi DB di background thread
                totalRevenue = laporanModel.calculateTotalRevenue();
                orderList = FXCollections.observableArrayList(laporanModel.getAllFinalOrders());
                return null;
            }

            @Override
            protected void succeeded() {
                // Update UI di JavaFX Application Thread
                
                // Update Total Revenue
                NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
                String formattedRevenue = formatRupiah.format(totalRevenue).replace(",00", "");
                totalRevenueLabel.setText(formattedRevenue);
                
                // Update Transaction Table
                transactionTable.setItems(orderList);
            }

            @Override
            protected void failed() {
                // Tangani Error di JavaFX Application Thread
                getException().printStackTrace();
                totalRevenueLabel.setText("Rp ERROR");
                transactionTable.setPlaceholder(new Label("Gagal memuat data transaksi."));
            }
        };
        
        new Thread(task).start();
    }
}