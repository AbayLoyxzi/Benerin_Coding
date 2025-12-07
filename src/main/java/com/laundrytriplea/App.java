package com.laundrytriplea;

import com.laundrytriplea.models.DatabaseConnection;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;
import java.sql.SQLException;

public class App extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            // 1. Pastikan koneksi database siap (termasuk buat tabel jika belum ada)
            DatabaseConnection db = new DatabaseConnection();
            System.out.println("Database Initialization Success.");

            // 2. Load FXML Login sebagai halaman awal
             URL fxmlLocation = getClass().getResource("/fxml/auth/Login.fxml"); 
            if (fxmlLocation == null) { 
                throw new RuntimeException("FXML file not found at /fxml/auth/Login.fxml"); 
            } 
 
            FXMLLoader loader = new FXMLLoader(fxmlLocation); 
            Scene scene = new Scene(loader.load()); 

            // 3. Load CSS
            URL cssLocation = getClass().getResource("/css/style.css");
            if (cssLocation != null) {
                scene.getStylesheets().add(cssLocation.toExternalForm());
            }

            primaryStage.setTitle("Laundry Triple A - Login");
            primaryStage.setScene(scene);
            primaryStage.setResizable(false);
            primaryStage.show();

            // Handle penutupan koneksi saat aplikasi ditutup
            primaryStage.setOnCloseRequest(e -> {
                db.close();
                System.out.println("Application closed. Database connection released.");
            });

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Failed to start application due to: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}