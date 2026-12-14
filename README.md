# Toko Bunga — Aplikasi Manajemen Toko Bunga (JavaFX MVC)

Aplikasi desktop berbasis JavaFX untuk mengelola katalog produk (`BuketBunga`, `BuketSnack`, `BungaPapan`), data pelanggan, serta transaksi dan log penjualan dengan penerapan **Separation of Concerns (SoC)**, arsitektur **Model-View-Controller (MVC)**, dan persistensi **File I/O**.

## Struktur Paket (MVC)

- `com.mycompany.tokobunga`: Kelas *bootstrapper* dan *wiring* JavaFX (`Launcher`, `Tokobunga`) untuk inisialisasi Model dan *dependency injection* ke Controller.
- `com.mycompany.tokobunga.model`: Entitas domain, aturan validasi & integritas data, koleksi *read-only*, transaksi, serta operasi File I/O.
- `com.mycompany.tokobunga.view`: Utilitas dialog (`DialogHelper`) dan berkas tata letak FXML (`DashboardView.fxml` di `src/main/resources/...`).
- `com.mycompany.tokobunga.controller`: Pengendali interaksi antarmuka (`DashboardController`), validasi masukan form, dan pembaruan tampilan/alert.
- `com.mycompany.tokobunga.test`: Pengujian terisolasi unit dan integrasi lapisan Model (`ModelTest`).

## Prasyarat Sistem

- Java Development Kit (JDK) sesuai konfigurasi `pom.xml`
- JavaFX (dikelola melalui Maven / konfigurasi proyek)
- Apache Maven / IDE (NetBeans)

## Cara Menjalankan Aplikasi & Pengujian

1. **Menjalankan Aplikasi JavaFX**:
   ```bash
   mvn clean javafx:run
