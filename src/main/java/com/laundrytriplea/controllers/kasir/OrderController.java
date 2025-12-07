package com.laundrytriplea.controllers.kasir;

import com.laundrytriplea.controllers.BaseController;
import com.laundrytriplea.models.DatabaseConnection;
import com.laundrytriplea.models.OrderModel;
import com.laundrytriplea.models.Pelanggan;
import com.laundrytriplea.models.SessionManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Objects;

public class OrderController extends BaseController {

    @FXML private TextField namaPelangganField;
    @FXML private TextField noTelpField;
    @FXML private TextField kasirField;
    @FXML private DatePicker tglMasukPicker;
    @FXML private DatePicker tglSelesaiPicker;
    @FXML private TextField qtyField;
    @FXML private ComboBox<String> metodePembayaranBox;
    @FXML private Label perkiraanTotalLabel;
    @FXML private Label errorLabel;
    
    private OrderModel orderModel;
    private int jumlahSepatu = 1;

    @FXML
    public void initialize() {
        super.initialize();
        orderButton.getStyleClass().add("sidebar-menu-item:selected");
        
        try {
            this.orderModel = new OrderModel(new DatabaseConnection());
        } catch (SQLException e) {
            System.err.println("Gagal inisialisasi OrderController: " + e.getMessage());
        }

        // Inisialisasi Field
        kasirField.setText(SessionManager.getCurrentUsername() + " (Anda)");
        tglMasukPicker.setValue(LocalDate.now());
        tglSelesaiPicker.setValue(LocalDate.now().plusDays(3)); // Default 3 hari
        metodePembayaranBox.setItems(FXCollections.observableArrayList("Cash", "Transfer"));
        metodePembayaranBox.setValue("Cash"); // Default
        
        qtyField.setText(String.valueOf(jumlahSepatu));
        updatePerkiraanTotal();
    }

    @FXML
    private void increaseQty() {
        jumlahSepatu++;
        qtyField.setText(String.valueOf(jumlahSepatu));
        updatePerkiraanTotal();
    }

    @FXML
    private void decreaseQty() {
        if (jumlahSepatu > 1) { // Min order 1 sepatu
            jumlahSepatu--;
            qtyField.setText(String.valueOf(jumlahSepatu));
            updatePerkiraanTotal();
        }
    }

    /** Method Overloading: Hitung perkiraan biaya menggunakan harga Reguler default (Rp 30.000) */
    private void updatePerkiraanTotal() {
        int perkiraan = OrderModel.hitungTotal(jumlahSepatu);
        perkiraanTotalLabel.setText(String.format("PERKIRAAN TOTAL BIAYA : Rp %d", perkiraan));
    }

    @FXML
    private void handleOrderEntry() {
        // 1. Ambil dan Validasi Data
        String nama = namaPelangganField.getText();
        String telp = noTelpField.getText();
        LocalDate tglMasuk = tglMasukPicker.getValue();
        LocalDate tglSelesai = tglSelesaiPicker.getValue();
        String metodePembayaran = metodePembayaranBox.getValue();
        
        if (nama.isEmpty() || telp.isEmpty() || tglMasuk == null || tglSelesai == null) {
            errorLabel.setText("Semua field data pelanggan dan tanggal harus diisi.");
            return;
        }

        try {
            int perkiraanBiaya = OrderModel.hitungTotal(jumlahSepatu);
            Pelanggan pelangganBaru = new Pelanggan(nama, telp);
            
            // 2. Simpan Data Awal ke DB (Pelanggan, Order, Sepatu Dummy)
            int[] newIds = orderModel.createNewOrder(
                pelangganBaru, tglMasuk, tglSelesai, 
                metodePembayaran, jumlahSepatu, perkiraanBiaya
            );
            
            int idOrderBaru = newIds[0];
            int idPelangganBaru = newIds[1];
            
            // 3. Set Session untuk halaman Detail Order
            SessionManager.setTempOrderData(idOrderBaru, idPelangganBaru, jumlahSepatu);
            
            // 4. Navigasi ke Detail Order
            loadScene("/fxml/kasir/DetailOrder.fxml");
            
        } catch (SQLException e) {
            e.printStackTrace();
            errorLabel.setText("Gagal menyimpan order. Cek koneksi DB.");
        }
    }
}