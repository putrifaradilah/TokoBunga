/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.tokobunga;

import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
/**
 *
 * @author Lenovo
 */

public class Tokobunga extends Application {

    private Toko tokoBunga;
    private Stage primaryStage;
    private Scene sceneLogin;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        tokoBunga = new Toko("Toko Bunga Melati");
        if (!tokoBunga.muatDataDariFile()) {
            System.out.println("-> [SYSTEM LOG] Memakai data awal bawaan program.");
            isiDataAwal();
        }

        sceneLogin = buatSceneLogin();

        primaryStage.setTitle("Toko Bunga - Login Petugas");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(420);
        primaryStage.setMinHeight(320);
        primaryStage.centerOnScreen();

        primaryStage.setOnCloseRequest(event -> {
            boolean keluar = DialogHelper.tampilkanKonfirmasi(
                    "Konfirmasi Keluar",
                    "Menutup Aplikasi Toko Bunga",
                    "Data akan disimpan sebelum keluar. Apakah Anda yakin ingin menutup aplikasi?");
            if (!keluar) {
                event.consume();
                return;
            }
            tokoBunga.simpanDataKeFile();
            System.out.println("Aplikasi ditutup. Data otomatis tersimpan.");
        });

        primaryStage.show();
    }

    private void isiDataAwal() {
        tokoBunga.tambahProduk(new BuketBunga("Buket Mawar", 50000, "Mawar Merah", 10));
        tokoBunga.tambahProduk(new BuketSnack("Buket Cokelat", 40000, 8, "Besar"));
        tokoBunga.tambahProduk(new BungaPapan("Happy Wedding", 150000, "Sedang", "Selamat Menempuh Hidup Baru"));
        tokoBunga.tambahProduk(new BuketBunga("Buket Tulip", 70000, "Tulip Kuning", 6));
        try {
            tokoBunga.tambahPelanggan("PLG001", new DataPelanggan("Alya", "081234567801"));
            tokoBunga.tambahPelanggan("PLG002", new DataPelanggan("Nadia", "081234567802"));
            tokoBunga.tambahPelanggan("PLG003", new DataPelanggan("Rizky", "081234567803"));
        } catch (DataTokoException e) {
            System.out.println("[CUSTOM EXCEPTION] " + e.getMessage());
        }
    }

    private Scene buatSceneLogin() {
        VBox rootLogin = new VBox(15);
        rootLogin.setPadding(new Insets(25));
        rootLogin.setAlignment(Pos.CENTER);
        rootLogin.setStyle("-fx-background-color: #fdf2f8;");

        Label lblJudul = new Label("TOKO BUNGA MELATI");
        lblJudul.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #831843;");
        Label lblSubjudul = new Label("Silakan login menggunakan akun petugas (admin / 1234)");
        lblSubjudul.setStyle("-fx-font-size: 12px; -fx-text-fill: #555555;");

        GridPane gridForm = new GridPane();
        gridForm.setHgap(10);
        gridForm.setVgap(10);
        gridForm.setAlignment(Pos.CENTER);

        Label lblUser = new Label("Username:");
        TextField tfUsername = new TextField();
        tfUsername.setPromptText("Masukkan username...");
        tfUsername.setPrefWidth(210);

        Label lblPass = new Label("Password:");
        PasswordField pfPassword = new PasswordField();
        pfPassword.setPromptText("Masukkan password...");
        pfPassword.setPrefWidth(210);

        gridForm.add(lblUser, 0, 0);
        gridForm.add(tfUsername, 1, 0);
        gridForm.add(lblPass, 0, 1);
        gridForm.add(pfPassword, 1, 1);

        Label lblInfoLogin = new Label("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
        lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");

        Button btnLogin = new Button("Masuk");
        btnLogin.setStyle("-fx-background-color: #be185d; -fx-text-fill: white; -fx-font-weight: bold;");
        btnLogin.setPrefWidth(100);

        Button btnReset = new Button("Reset");
        btnReset.setStyle("-fx-background-color: #e2e8f0; -fx-text-fill: #1e293b;");
        btnReset.setPrefWidth(100);

        HBox boxTombol = new HBox(10, btnLogin, btnReset);
        boxTombol.setAlignment(Pos.CENTER);

        rootLogin.getChildren().addAll(lblJudul, lblSubjudul, gridForm, boxTombol, lblInfoLogin);
        Scene scene = new Scene(rootLogin, 420, 300);

        Runnable aksiLogin = () -> {
            String user = tfUsername.getText().trim();
            String pass = pfPassword.getText();

            if (user.equalsIgnoreCase("admin") && pass.equals("1234")) {
                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");

                tampilkanDashboardFXML(primaryStage, tokoBunga);
            } else {
                lblInfoLogin.setText("Login gagal! Gunakan username 'admin' dan password '1234'.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #dc2626;");
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Login Gagal",
                        "Username atau password salah. Gunakan admin / 1234.");
            }
        };

        btnLogin.setOnAction(event -> aksiLogin.run());
        pfPassword.setOnAction(event -> aksiLogin.run());
        btnReset.setOnAction(event -> {
            tfUsername.clear();
            pfPassword.clear();
            lblInfoLogin.setText("Form login telah dibersihkan.");
            lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");
        });

        btnLogin.setOnMouseEntered(event ->
                btnLogin.setStyle("-fx-background-color: #9d174d; -fx-text-fill: white; -fx-font-weight: bold;"));
        btnLogin.setOnMouseExited(event ->
                btnLogin.setStyle("-fx-background-color: #be185d; -fx-text-fill: white; -fx-font-weight: bold;"));

        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Shortcut [ESC] ditekan: Form direset.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #0284c7;");
            }
        });

        return scene;
    }

    private void tampilkanDashboardFXML(Stage stage, Toko toko) {
        try {
            java.net.URL fxmlUrl = getClass().getResource("/com/mycompany/tokobunga/DashboardView.fxml");
            if (fxmlUrl == null) {
                throw new IOException("File /com/mycompany/tokobunga/DashboardView.fxml tidak ditemukan di resources.");
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();

            DashboardController controller = loader.getController();
            controller.initData(toko);

            Scene scene = new Scene(root, 980, 660);
            stage.setTitle("Sistem Manajemen Toko Bunga - Modul 14");
            stage.setResizable(true);
            stage.setMinWidth(820);
            stage.setMinHeight(540);
            stage.setScene(scene);
            stage.centerOnScreen();
            stage.show();
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Memuat FXML",
                    "Tidak dapat memuat DashboardView.fxml: " + e.getMessage());
            e.printStackTrace();
        }
    }
    public static void main(String[] args) {
       launch(args);
    }
}