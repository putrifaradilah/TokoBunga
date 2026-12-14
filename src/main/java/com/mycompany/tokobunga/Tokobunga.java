package com.mycompany.tokobunga;

import com.mycompany.tokobunga.controller.DashboardController;
import com.mycompany.tokobunga.model.BuketBunga;
import com.mycompany.tokobunga.model.BuketSnack;
import com.mycompany.tokobunga.model.BungaPapan;
import com.mycompany.tokobunga.model.DataPelanggan;
import com.mycompany.tokobunga.model.DataTokoException;
import com.mycompany.tokobunga.model.Toko;
import com.mycompany.tokobunga.view.DialogHelper;
import java.io.IOException;
import java.net.URL;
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
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Tokobunga extends Application {

    private static final String PATH_DASHBOARD_FXML = "/com/mycompany/tokobunga/DashboardView.fxml";
    private static final String GAYA_NETRAL = "-fx-font-size: 11px; -fx-text-fill: #666666;";
    private static final String GAYA_ERROR = "-fx-font-size: 11px; -fx-text-fill: #dc2626;";
    private static final String GAYA_FIELD_ERROR = "-fx-border-color: #dc2626; -fx-border-width: 1.5;";
    private static final String USERNAME_PETUGAS = "admin";
    private static final String PASSWORD_PETUGAS = "1234";

    private Toko tokoBunga;
    private Stage primaryStage;
    private Scene sceneLogin;
    private Scene sceneDashboard;
    private DashboardController dashboardController;

    /**
     * Menginisialisasi Model, memuat data tersimpan, dan menampilkan halaman login.
     *
     * @param stage jendela utama aplikasi JavaFX
     */
    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        this.tokoBunga = new Toko("Toko Bunga Melati");

        try {
            tokoBunga.muatDataDariFile();
            if (tokoBunga.getJumlahProduk() == 0 && tokoBunga.getJumlahPelanggan() == 0) {
                isiDataAwal();
            }
        } catch (IOException | ClassNotFoundException e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Peringatan Muat Data",
                    "Gagal memuat data awal dari berkas, memakai data awal bawaan.", e.getMessage());
            isiDataAwal();
        }

        sceneLogin = buatSceneLogin();

        primaryStage.setTitle("Toko Bunga - Login Petugas");
        primaryStage.setScene(sceneLogin);
        aturUkuranLogin();

        primaryStage.setOnCloseRequest(event -> {
            boolean setuju = DialogHelper.tampilkanKonfirmasi("Konfirmasi Keluar",
                    "Tutup Aplikasi Toko Bunga?",
                    "Seluruh data akan disimpan otomatis ke data_toko.dat sebelum aplikasi ditutup.");
            if (setuju) {
                try {
                    tokoBunga.simpanDataKeFile();
                } catch (IOException e) {
                    DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Menyimpan",
                            "Data gagal disimpan saat menutup aplikasi.", e.getMessage());
                }
            } else {
                event.consume();
            }
        });

        primaryStage.show();
    }

    private void isiDataAwal() {
        try {
            tokoBunga.tambahProduk(new BuketBunga("Buket Mawar", 50000, "Mawar Merah", 10));
            tokoBunga.tambahProduk(new BuketSnack("Buket Cokelat", 40000, 8, "Besar"));
            tokoBunga.tambahProduk(new BungaPapan("Happy Wedding", 150000, "Sedang", "Selamat Menempuh Hidup Baru"));
            tokoBunga.tambahProduk(new BuketBunga("Buket Tulip", 70000, "Tulip Kuning", 6));

            tokoBunga.tambahPelanggan("PLG001", new DataPelanggan("Alya", "081234567801"));
            tokoBunga.tambahPelanggan("PLG002", new DataPelanggan("Nadia", "081234567802"));
            tokoBunga.tambahPelanggan("PLG003", new DataPelanggan("Rizky", "081234567803"));
        } catch (DataTokoException e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Peringatan Data Awal",
                    "Sebagian data awal tidak ditambahkan.", e.getMessage());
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

        TextField tfUsername = new TextField();
        tfUsername.setPromptText("Masukkan username...");
        tfUsername.setPrefWidth(210);

        PasswordField pfPassword = new PasswordField();
        pfPassword.setPromptText("Masukkan password...");
        pfPassword.setPrefWidth(210);

        gridForm.add(new Label("Username:"), 0, 0);
        gridForm.add(tfUsername, 1, 0);
        gridForm.add(new Label("Password:"), 0, 1);
        gridForm.add(pfPassword, 1, 1);

        Label lblInfoLogin = new Label("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
        lblInfoLogin.setWrapText(true);
        lblInfoLogin.setStyle(GAYA_NETRAL);

        Button btnLogin = new Button("Masuk");
        btnLogin.setStyle("-fx-background-color: #be185d; -fx-text-fill: white; -fx-font-weight: bold;");
        btnLogin.setPrefWidth(100);

        Button btnReset = new Button("Reset");
        btnReset.setStyle("-fx-background-color: #e2e8f0; -fx-text-fill: #1e293b;");
        btnReset.setPrefWidth(100);

        HBox boxTombol = new HBox(10, btnLogin, btnReset);
        boxTombol.setAlignment(Pos.CENTER);

        rootLogin.getChildren().addAll(lblJudul, lblSubjudul, gridForm, boxTombol, lblInfoLogin);
        Scene scene = new Scene(rootLogin, 460, 330);

        Runnable aksiLogin = () -> {
            tfUsername.setStyle("");
            pfPassword.setStyle("");
            String user = tfUsername.getText().trim();
            String pass = pfPassword.getText();

            if (user.isEmpty() || pass.isEmpty()) {
                if (user.isEmpty()) tfUsername.setStyle(GAYA_FIELD_ERROR);
                if (pass.isEmpty()) pfPassword.setStyle(GAYA_FIELD_ERROR);
                lblInfoLogin.setText("Username dan password wajib diisi.");
                lblInfoLogin.setStyle(GAYA_ERROR);
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Form Belum Lengkap",
                        "Username dan password tidak boleh kosong.");
                return;
            }

            if (!(user.equalsIgnoreCase(USERNAME_PETUGAS) && pass.equals(PASSWORD_PETUGAS))) {
                tfUsername.setStyle(GAYA_FIELD_ERROR);
                pfPassword.setStyle(GAYA_FIELD_ERROR);
                pfPassword.clear();
                lblInfoLogin.setText("Login gagal! Gunakan username 'admin' dan password '1234'.");
                lblInfoLogin.setStyle(GAYA_ERROR);
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Login Gagal",
                        "Username atau password salah.");
                return;
            }

            if (muatDashboard(user)) {
                primaryStage.setTitle("Toko Bunga - Dashboard Utama");
                primaryStage.setScene(sceneDashboard);
                primaryStage.setResizable(true);
                primaryStage.setMinWidth(900);
                primaryStage.setMinHeight(600);
                primaryStage.setWidth(1000);
                primaryStage.setHeight(700);
                primaryStage.centerOnScreen();

                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
                lblInfoLogin.setStyle(GAYA_NETRAL);
            }
        };

        btnLogin.setOnAction(event -> aksiLogin.run());
        pfPassword.setOnAction(event -> aksiLogin.run());
        btnReset.setOnAction(event -> {
            tfUsername.clear();
            pfPassword.clear();
            tfUsername.setStyle("");
            pfPassword.setStyle("");
            lblInfoLogin.setText("Form login telah dibersihkan.");
            lblInfoLogin.setStyle(GAYA_NETRAL);
        });

        btnLogin.setOnMouseEntered(event ->
                btnLogin.setStyle("-fx-background-color: #9d174d; -fx-text-fill: white; -fx-font-weight: bold;"));
        btnLogin.setOnMouseExited(event ->
                btnLogin.setStyle("-fx-background-color: #be185d; -fx-text-fill: white; -fx-font-weight: bold;"));

        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                tfUsername.clear();
                pfPassword.clear();
                tfUsername.setStyle("");
                pfPassword.setStyle("");
                lblInfoLogin.setText("Shortcut [ESC] ditekan: form direset.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #0284c7;");
            }
        });

        return scene;
    }

    private boolean muatDashboard(String namaPetugas) {
        try {
            if (sceneDashboard == null) {
                URL lokasiFxml = getClass().getResource(PATH_DASHBOARD_FXML);
                if (lokasiFxml == null) {
                    throw new IOException("File " + PATH_DASHBOARD_FXML + " tidak ditemukan.");
                }
                FXMLLoader loader = new FXMLLoader(lokasiFxml);
                Parent root = loader.load();
                dashboardController = loader.getController();
                sceneDashboard = new Scene(root, 1000, 700);
                sceneDashboard.getAccelerators().put(
                        new KeyCodeCombination(KeyCode.S, KeyCombination.CONTROL_DOWN),
                        dashboardController::handleSimpanData
                );
            }
            dashboardController.initData(tokoBunga, namaPetugas, this::kembaliKeLogin);
            return true;
        } catch (IOException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Memuat Tampilan",
                    "Tampilan Dashboard (FXML) tidak dapat dimuat", e.getMessage());
        } catch (RuntimeException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Sistem",
                    "Terjadi kesalahan saat menyiapkan Dashboard", String.valueOf(e.getMessage()));
        }
        return false;
    }

    private void kembaliKeLogin() {
        primaryStage.setTitle("Toko Bunga - Login Petugas");
        primaryStage.setScene(sceneLogin);
        aturUkuranLogin();
    }

    private void aturUkuranLogin() {
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(0);
        primaryStage.setMinHeight(0);
        primaryStage.setWidth(460);
        primaryStage.setHeight(360);
        primaryStage.centerOnScreen();
    }

   
    public static void main(String[] args) {
        launch(args);
    }
}