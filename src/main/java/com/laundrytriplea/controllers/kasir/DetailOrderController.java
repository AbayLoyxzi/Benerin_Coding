package com.laundrytriplea.controllers.kasir;

import com.laundrytriplea.controllers.BaseController;
import com.laundrytriplea.models.DatabaseConnection;
import com.laundrytriplea.models.Layanan;
import com.laundrytriplea.models.OrderModel;
import com.laundrytriplea.models.Sepatu;
import com.laundrytriplea.models.SessionManager;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.geometry.HPos; // <-- PERBAIKAN: Import yang hilang
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DetailOrderController extends BaseController {

    @FXML private Label infoLabel;
    @FXML private VBox detailSepatuContainer;
    @FXML private ComboBox<Layanan> layananBox;
    @FXML private Label totalFinalLabel;
    @FXML private Label errorLabel;

    private OrderModel orderModel;
    private List<Sepatu> sepatuList = new ArrayList<>();
    private List<TextField> jenisFields = new ArrayList<>();
    private List<TextField> warnaFields = new ArrayList<>();
    private List<TextField> ukuranFields = new ArrayList<>();
    
    // Inisialisasi awal nilai sesi
    private final int idOrder = SessionManager.getTempIdOrder();
    private final int jumlahSepatu = SessionManager.getTempJumlahSepatu();
    private int hargaLayananTerpilih = 0;

    @FXML
    public void initialize() {
        super.initialize();
        if (orderButton != null) {
             orderButton.getStyleClass().add("sidebar-menu-item:selected");
        }

        if (idOrder == -1 || jumlahSepatu <= 0) {
            infoLabel.setText("Kesalahan: Data order awal tidak ditemukan.");
            return;
        }

        infoLabel.setText(String.format("Anda sedang mengisi detail untuk %d pasang sepatu (ID Order: %d)", jumlahSepatu, idOrder));

        try {
            this.orderModel = new OrderModel(new DatabaseConnection()); 
            
            loadLayananAndSepatuData(); 
            generateDynamicInputFields();
            
            layananBox.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
                calculateTotal();
            });
            
        } catch (SQLException e) {
            e.printStackTrace();
            errorLabel.setText("Gagal inisialisasi data: Cek koneksi DB.");
        }
    }

    private void loadLayananAndSepatuData() {
        Task<Void> loadTask = new Task<>() {
            List<Layanan> layanan;
            List<Sepatu> tempSepatuList;

            @Override
            protected Void call() throws Exception {
                layanan = orderModel.getAllLayanan();
                tempSepatuList = orderModel.getSepatuIdsByOrder(idOrder);
                return null;
            }

            @Override
            protected void succeeded() {
                layananBox.setItems(FXCollections.observableArrayList(layanan));
                sepatuList = tempSepatuList;
            }

            @Override
            protected void failed() {
                errorLabel.setText("Gagal memuat Layanan atau ID Sepatu dari DB.");
                getException().printStackTrace();
            }
        };

        new Thread(loadTask).start();
    }
    
    private void generateDynamicInputFields() {
        // Objek ColumnConstraints dideklarasikan di luar loop
        // HPos digunakan di sini, sehingga import-nya WAJIB
        ColumnConstraints col0 = new ColumnConstraints(100, 100, 100, Priority.NEVER, HPos.LEFT, true);
        ColumnConstraints col123 = new ColumnConstraints(150, 200, Double.MAX_VALUE, Priority.ALWAYS, HPos.LEFT, true);
        
        // Header Grid
        GridPane header = createDetailGrid(0);
        header.getColumnConstraints().addAll(col0, col123, col123, col123);
        
        header.add(new Label("Jenis Sepatu"), 1, 0);
        header.add(new Label("Warna Sepatu"), 2, 0);
        header.add(new Label("Ukuran (EU)"), 3, 0);
        header.getStyleClass().add("form-section-title");
        detailSepatuContainer.getChildren().add(header);

        // Baris Input Dinamis
        for (int i = 0; i < jumlahSepatu; i++) {
            GridPane grid = createDetailGrid(i + 1);
            grid.getColumnConstraints().addAll(col0, col123, col123, col123);
            
            Label noLabel = new Label("Sepatu Ke-" + (i + 1));
            noLabel.getStyleClass().add("form-input-label");

            TextField jenis = new TextField();
            jenis.setPromptText("Jenis (e.g., Sneakers, Boots)");
            jenisFields.add(jenis);

            TextField warna = new TextField();
            warna.setPromptText("Warna");
            warnaFields.add(warna);
            
            TextField ukuran = new TextField();
            ukuran.setPromptText("Ukuran");
            ukuranFields.add(ukuran);
            
            grid.add(noLabel, 0, 0);
            grid.add(jenis, 1, 0);
            grid.add(warna, 2, 0);
            grid.add(ukuran, 3, 0);
            
            detailSepatuContainer.getChildren().add(grid);
        }
    }
    
    private GridPane createDetailGrid(int rowIndex) {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(5, 0, 5, 0));
        return grid;
    }

    /** Hitung Total Akhir berdasarkan layanan terpilih dan jumlah sepatu */
    @FXML
    private void calculateTotal() {
        Layanan selectedLayanan = layananBox.getSelectionModel().getSelectedItem();
        if (selectedLayanan != null) {
            hargaLayananTerpilih = selectedLayanan.getHarga();
            int totalFinal = OrderModel.hitungTotal(jumlahSepatu, hargaLayananTerpilih);
            
            NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
            String formattedTotal = formatRupiah.format(totalFinal).replace(",00", "");
            
            totalFinalLabel.setText("TOTAL AKHIR : " + formattedTotal);
        } else {
            totalFinalLabel.setText("TOTAL AKHIR : Rp 0");
            hargaLayananTerpilih = 0;
        }
        errorLabel.setText(""); 
    }

    @FXML
    private void handleFinalizeOrder() {
        errorLabel.setText("");

        // 1. Validasi Layanan
        Layanan selectedLayanan = layananBox.getSelectionModel().getSelectedItem();
        if (selectedLayanan == null || hargaLayananTerpilih == 0) {
            errorLabel.setText("Pilih Layanan terlebih dahulu.");
            return;
        }
        
        // 2. Validasi Input Detail Sepatu & Update Objek Sepatu
        List<Sepatu> finalSepatuList = new ArrayList<>();
        int totalFinal = OrderModel.hitungTotal(jumlahSepatu, hargaLayananTerpilih);
        
        for (int i = 0; i < jumlahSepatu; i++) {
            if (i >= sepatuList.size()) {
                errorLabel.setText("Kesalahan data: Jumlah input tidak sesuai dengan ID sepatu yang dimuat.");
                return;
            }
            
            String jenis = jenisFields.get(i).getText().trim();
            String warna = warnaFields.get(i).getText().trim();
            String ukuranStr = ukuranFields.get(i).getText().trim();
            
            if (jenis.isEmpty() || warna.isEmpty() || ukuranStr.isEmpty()) {
                errorLabel.setText("Detail Sepatu ke-" + (i + 1) + " harus diisi lengkap.");
                return;
            }
            
            try {
                int ukuran = Integer.parseInt(ukuranStr);
                
                Sepatu s = sepatuList.get(i); 
                
                s.setJenisSepatu(jenis);
                s.setWarnaSepatu(warna);
                s.setUkuranSepatu(ukuran);
                
                finalSepatuList.add(s);
                
            } catch (NumberFormatException e) {
                errorLabel.setText("Ukuran sepatu ke-" + (i + 1) + " harus berupa angka.");
                return;
            }
        }
        
        int idLayananTerpilih = selectedLayanan.getIdLayanan();

        Task<Void> finalizeTask = new Task<>() {
            @Override
            protected Void call() throws SQLException {
                orderModel.updateFinalOrder(idOrder, finalSepatuList, idLayananTerpilih, hargaLayananTerpilih, totalFinal);
                return null;
            }

            @Override
            protected void succeeded() {
                showNotaAlert(finalSepatuList, totalFinal, selectedLayanan.getNamaLayanan());
                
                SessionManager.setTempOrderData(-1, -1, 0); 
                loadScene("/fxml/kasir/KasirDashboard.fxml");
            }

            @Override
            protected void failed() {
                errorLabel.setText("Gagal finalisasi order ke database: " + getException().getMessage());
                getException().printStackTrace();
            }
        };
        
        new Thread(finalizeTask).start();
    }
    
    private void showNotaAlert(List<Sepatu> detailList, int totalBiaya, String namaLayanan) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("NOTA TRANSAKSI LAUNDRY TRIPLE A");
        alert.setHeaderText("Pembayaran Berhasil. Laundry Siap Diproses.");

        StringBuilder content = new StringBuilder();
        content.append("--- Ringkasan Order ---\n");
        content.append(String.format("ID Order: %d\n", idOrder));
        content.append(String.format("Pelanggan ID: %d\n", SessionManager.getTempIdPelanggan()));
        content.append(String.format("Layanan Dipilih: %s (Rp %d/pasang)\n", namaLayanan, hargaLayananTerpilih));
        content.append("----------------------------\n");
        content.append("Detail Item:\n");

        int i = 1;
        for (Sepatu s : detailList) {
            content.append(String.format("  %d. Jenis: %s | Warna: %s | Ukuran: %d\n", 
                i++, s.getJenisSepatu(), s.getWarnaSepatu(), s.getUkuranSepatu()));
        }
        content.append("\n======================\n");
        
        NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        String formattedTotal = formatRupiah.format(totalBiaya).replace(",00", "");
        
        content.append(String.format("TOTAL AKHIR (SUDAH BAYAR): %s\n", formattedTotal));
        content.append("======================");
        
        alert.setContentText(content.toString());
        alert.getDialogPane().setPrefWidth(500);
        alert.showAndWait();
    }
}