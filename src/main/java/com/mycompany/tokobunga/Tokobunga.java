/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.tokobunga;
import javafx.application.Application;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Stage;
/**
 *
 * @author Lenovo
 */

public class Tokobunga extends Application {
    private Toko tokoBunga;

    private Stage primaryStage;
    private Scene sceneLogin;
    private Scene sceneDashboard;

    private Label lblPetugasAktif;
    private Label lblStatistik;
    private Label lblStatusBar;
    private TextArea taDaftarProduk;
    private TextField tfCari;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        tokoBunga = new Toko("Toko Bunga Melati");
        if (!tokoBunga.muatDataDariFile()) {
            System.out.println("-> [SYSTEM LOG] Memakai data awal bawaan program.");
            isiDataAwal();
        }

        sceneLogin = buatSceneLogin();
        sceneDashboard = buatSceneDashboard();

        primaryStage.setTitle("Toko Bunga - Login Petugas");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false); 
        primaryStage.setMinWidth(420);
        primaryStage.setMinHeight(320);
        primaryStage.centerOnScreen();

        primaryStage.setOnCloseRequest(event -> {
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
                lblPetugasAktif.setText("Petugas: " + user);
                perbaruiTampilanProduk();
                lblStatusBar.setText("Berhasil login sebagai " + user + ".");

                primaryStage.setTitle("Toko Bunga - Dashboard Utama");
                primaryStage.setScene(sceneDashboard);
                primaryStage.setResizable(true);
                primaryStage.setMinWidth(820);
                primaryStage.setMinHeight(540);
                primaryStage.centerOnScreen();

                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");
            } else {
                lblInfoLogin.setText("Login gagal! Gunakan username 'admin' dan password '1234'.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #dc2626;");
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

    private Scene buatSceneDashboard() {
   
        BorderPane rootDashboard = new BorderPane();

        HBox navbar = new HBox(15);
        navbar.setPadding(new Insets(12, 20, 12, 20));
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setStyle("-fx-background-color: #831843;");

        Label lblAppTitle = new Label("TOKO BUNGA MELATI - DASHBOARD");
        lblAppTitle.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        lblPetugasAktif = new Label("Petugas: -");
        lblPetugasAktif.setStyle("-fx-text-fill: #fce7f3; -fx-font-size: 13px;");

        Button btnLogout = new Button("Logout");
        btnLogout.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-font-weight: bold;");

        navbar.getChildren().addAll(lblAppTitle, spacer, lblPetugasAktif, btnLogout);
        rootDashboard.setTop(navbar);

        VBox sidebar = new VBox(12);
        sidebar.setPadding(new Insets(15));
        sidebar.setPrefWidth(210);
        sidebar.setStyle("-fx-background-color: #fce7f3; -fx-border-color: #f9a8d4; -fx-border-width: 0 1 0 0;");

        Label lblMenu = new Label("PANEL KONTROL");
        lblMenu.setStyle("-fx-font-weight: bold; -fx-text-fill: #831843;");

        lblStatistik = new Label();
        lblStatistik.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");

        Button btnSimpanFile = new Button("Simpan Data (.dat)");
        btnSimpanFile.setMaxWidth(Double.MAX_VALUE);

        Button btnRefresh = new Button("Muat Ulang Daftar");
        btnRefresh.setMaxWidth(Double.MAX_VALUE);

        Label lblHintMouse = new Label("Tip: Klik ganda area daftar produk untuk refresh cepat.");
        lblHintMouse.setWrapText(true);
        lblHintMouse.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");

        sidebar.getChildren().addAll(lblMenu, lblStatistik, btnSimpanFile, btnRefresh, lblHintMouse);
        rootDashboard.setLeft(sidebar);

        VBox kontenUtama = new VBox(12);
        kontenUtama.setPadding(new Insets(15));

        Label lblFormHeader = new Label("Tambah Produk Baru");
        lblFormHeader.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #831843;");

        GridPane gridProduk = new GridPane();
        gridProduk.setHgap(10);
        gridProduk.setVgap(8);

        ComboBox<String> cbJenis = new ComboBox<>();
        cbJenis.getItems().addAll("Buket Bunga", "Buket Snack", "Bunga Papan");
        cbJenis.setValue("Buket Bunga");
        cbJenis.setPrefWidth(220);

        TextField tfNama = new TextField();
        tfNama.setPromptText("Contoh: Buket Mawar");
        tfNama.setPrefWidth(220);

        TextField tfHarga = new TextField();
        tfHarga.setPromptText("Contoh: 50000");

        Label lblKhusus1 = new Label("Jenis Bunga:");
        TextField tfKhusus1 = new TextField();
        tfKhusus1.setPromptText("Contoh: Mawar Merah");

        Label lblKhusus2 = new Label("Jumlah Bunga:");
        TextField tfKhusus2 = new TextField();
        tfKhusus2.setPromptText("Contoh: 10");

        Button btnTambah = new Button("Tambah Produk");
        btnTambah.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;");

        gridProduk.add(new Label("Jenis Produk:"), 0, 0);
        gridProduk.add(cbJenis, 1, 0);
        gridProduk.add(new Label("Nama Produk:"), 0, 1);
        gridProduk.add(tfNama, 1, 1);
        gridProduk.add(new Label("Harga Dasar (Rp):"), 0, 2);
        gridProduk.add(tfHarga, 1, 2);
        gridProduk.add(lblKhusus1, 0, 3);
        gridProduk.add(tfKhusus1, 1, 3);
        gridProduk.add(lblKhusus2, 0, 4);
        gridProduk.add(tfKhusus2, 1, 4);
        gridProduk.add(btnTambah, 1, 5);

        HBox barCari = new HBox(10);
        barCari.setAlignment(Pos.CENTER_LEFT);
        tfCari = new TextField();
        tfCari.setPromptText("Ketik nama produk untuk Live Search...");
        HBox.setHgrow(tfCari, Priority.ALWAYS);
        barCari.getChildren().addAll(new Label("Cari Produk:"), tfCari);

        taDaftarProduk = new TextArea();
        taDaftarProduk.setEditable(false);
        taDaftarProduk.setPrefRowCount(8);
        taDaftarProduk.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 12px;");
        VBox.setVgrow(taDaftarProduk, Priority.ALWAYS);

        kontenUtama.getChildren().addAll(lblFormHeader, gridProduk, barCari, taDaftarProduk);
        rootDashboard.setCenter(kontenUtama);


        HBox statusBar = new HBox();
        statusBar.setPadding(new Insets(8, 15, 8, 15));
        statusBar.setStyle("-fx-background-color: #f1f5f9; -fx-border-color: #cbd5e1; -fx-border-width: 1 0 0 0;");
        lblStatusBar = new Label("Siap digunakan.");
        lblStatusBar.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");
        statusBar.getChildren().add(lblStatusBar);
        rootDashboard.setBottom(statusBar);

 
        cbJenis.setOnAction(event -> {
            String jenis = cbJenis.getValue();
            if ("Buket Bunga".equals(jenis)) {
                lblKhusus1.setText("Jenis Bunga:");
                tfKhusus1.setPromptText("Contoh: Mawar Merah");
                lblKhusus2.setText("Jumlah Bunga:");
                tfKhusus2.setPromptText("Contoh: 10");
            } else if ("Buket Snack".equals(jenis)) {
                lblKhusus1.setText("Jumlah Snack:");
                tfKhusus1.setPromptText("Contoh: 8");
                lblKhusus2.setText("Ukuran (Kecil/Besar):");
                tfKhusus2.setPromptText("Kecil atau Besar");
            } else {
                lblKhusus1.setText("Ukuran (Kecil/Sedang/Besar):");
                tfKhusus1.setPromptText("Kecil, Sedang, atau Besar");
                lblKhusus2.setText("Ucapan:");
                tfKhusus2.setPromptText("Contoh: Selamat Ulang Tahun");
            }
            tfKhusus1.clear();
            tfKhusus2.clear();
        });


        btnTambah.setOnAction(event -> {
            try {
                String jenis = cbJenis.getValue();
                String nama = tfNama.getText().trim();
                String k1 = tfKhusus1.getText().trim();
                String k2 = tfKhusus2.getText().trim();

                if (nama.isEmpty() || tfHarga.getText().trim().isEmpty() || k1.isEmpty() || k2.isEmpty()) {
                    lblStatusBar.setText("Gagal: Semua kolom wajib diisi!");
                    return;
                }
                int harga = Integer.parseInt(tfHarga.getText().trim());
                if (harga <= 0) {
                    throw new DataTokoException("Harga dasar harus lebih dari 0.");
                }

                if ("Buket Bunga".equals(jenis)) {
                    int jumlahBunga = Integer.parseInt(k2);
                    if (jumlahBunga <= 0) {
                        throw new DataTokoException("Jumlah bunga harus lebih dari 0.");
                    }
                    tokoBunga.tambahProduk(new BuketBunga(nama, harga, k1, jumlahBunga));
                } else if ("Buket Snack".equals(jenis)) {
                    int jumlahSnack = Integer.parseInt(k1);
                    if (jumlahSnack <= 0) {
                        throw new DataTokoException("Jumlah snack harus lebih dari 0.");
                    }
                    if (!k2.equalsIgnoreCase("Kecil") && !k2.equalsIgnoreCase("Besar")) {
                        throw new DataTokoException("Ukuran harus Kecil atau Besar.");
                    }
                    tokoBunga.tambahProduk(new BuketSnack(nama, harga, jumlahSnack, k2));
                } else {
                    tokoBunga.tambahProduk(new BungaPapan(nama, harga, k1, k2));
                }

                tfNama.clear();
                tfHarga.clear();
                tfKhusus1.clear();
                tfKhusus2.clear();
                perbaruiTampilanProduk();
                lblStatusBar.setText("Sukses: Produk \"" + nama + "\" berhasil ditambahkan.");
            } catch (NumberFormatException e) {
                lblStatusBar.setText("Error: Harga / jumlah harus berupa angka!");
            } catch (DataTokoException e) {
                lblStatusBar.setText("Error: " + e.getMessage());
            }
        });

        btnSimpanFile.setOnAction(event -> {
            tokoBunga.simpanDataKeFile();
            lblStatusBar.setText("Data produk & pelanggan berhasil disimpan ke data_toko.dat.");
        });

        btnRefresh.setOnAction(event -> {
            tfCari.clear();
            perbaruiTampilanProduk();
            lblStatusBar.setText("Daftar produk berhasil dimuat ulang.");
        });

        btnLogout.setOnAction(event -> {
            tokoBunga.simpanDataKeFile();
            primaryStage.setTitle("Toko Bunga - Login Petugas");
            primaryStage.setScene(sceneLogin);
            primaryStage.setResizable(false);
            primaryStage.setMinWidth(420);
            primaryStage.setMinHeight(320);
            primaryStage.setWidth(420);
            primaryStage.setHeight(330);
            primaryStage.centerOnScreen();
        });

        tfCari.setOnKeyReleased(event -> {
            String kataKunci = tfCari.getText();
            taDaftarProduk.setText(tokoBunga.cariProdukLiveTeks(kataKunci));
            lblStatusBar.setText("Filter pencarian aktif: \"" + kataKunci + "\"");
        });

        btnTambah.setOnMouseEntered(event -> {
            btnTambah.setStyle("-fx-background-color: #15803d; -fx-text-fill: white; -fx-font-weight: bold;");
            lblStatusBar.setText("Klik untuk menambahkan produk baru ke toko.");
        });
        btnTambah.setOnMouseExited(event ->
                btnTambah.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;"));

        taDaftarProduk.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                tfCari.clear();
                perbaruiTampilanProduk();
                lblStatusBar.setText("Double-click terdeteksi: Daftar produk disegarkan.");
            }
        });

        return new Scene(rootDashboard, 860, 560);
    }

  
    private void perbaruiTampilanProduk() {
        taDaftarProduk.setText(tokoBunga.getSemuaProdukTeks());
        lblStatistik.setText(
                "Nama: " + tokoBunga.getNamaToko() + "\n"
                + "Total Produk    : " + tokoBunga.getJumlahProduk() + "\n"
                + "Total Pelanggan : " + tokoBunga.getJumlahPelanggan()
        );
    }

    public static void main(String[] args) {
  
        launch(args);
    }
}
