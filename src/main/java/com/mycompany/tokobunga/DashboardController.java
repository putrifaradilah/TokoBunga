/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.tokobunga;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

/**
 *
 * @author Lenovo
 */
public class DashboardController {

    private Toko toko;
    private final List<Integer> indeksTampil = new ArrayList<>();

    @FXML private Label lblJudulToko;
    @FXML private Label lblStatusBar;
    @FXML private Label lblStatistik;

    @FXML private ToggleGroup tgJenisProduk;
    @FXML private RadioButton rbBuketBunga;
    @FXML private RadioButton rbBuketSnack;
    @FXML private RadioButton rbBungaPapan;

    @FXML private TextField tfNamaProduk;
    @FXML private Label lblErrorNama;
    @FXML private TextField tfHarga;
    @FXML private Label lblErrorHarga;
    @FXML private ComboBox<String> cbKategori;
    @FXML private Label lblErrorKategori;
    @FXML private DatePicker dpTanggalMasuk;
    @FXML private Label lblErrorTanggal;
    @FXML private Label lblAtributKhusus;
    @FXML private TextField tfAtributKhusus;
    @FXML private Label lblErrorKhusus;
    @FXML private TextArea taCatatan;
    @FXML private CheckBox chkTersedia;

    @FXML private TextField tfCariProduk;
    @FXML private ListView<String> lvProduk;

    @FXML private TextField tfIdPelanggan;
    @FXML private Label lblErrorIdPlg;
    @FXML private TextField tfNamaPelanggan;
    @FXML private Label lblErrorNamaPlg;
    @FXML private TextField tfNoHp;
    @FXML private Label lblErrorHp;
    @FXML private ListView<String> lvPelanggan;

    @FXML
    public void initialize() {
        cbKategori.getItems().addAll("Wisuda", "Pernikahan", "Ulang Tahun", "Ucapan Selamat", "Duka Cita");
        dpTanggalMasuk.setValue(LocalDate.now());
    }

    public void initData(Toko toko) {
        this.toko = toko;
        if (toko != null && lblJudulToko != null) {
            lblJudulToko.setText(toko.getNamaToko().toUpperCase());
        }
        refreshTampilan();
    }

    @FXML
    private void handlePilihJenis(ActionEvent event) {
        if (rbBuketBunga.isSelected()) {
            lblAtributKhusus.setText("Jenis Bunga:");
            tfAtributKhusus.setPromptText("Contoh: Mawar Merah");
        } else if (rbBuketSnack.isSelected()) {
            lblAtributKhusus.setText("Jumlah Snack:");
            tfAtributKhusus.setPromptText("Contoh: 8");
        } else {
            lblAtributKhusus.setText("Ukuran Papan:");
            tfAtributKhusus.setPromptText("Contoh: Sedang");
        }
        lblErrorKhusus.setText("");
        tfAtributKhusus.setStyle("");
    }

    @FXML
    private void handleAksiProduk(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnTambahProduk".equals(sumber.getId())) {
            prosesTambahProduk();
        } else if ("btnResetProduk".equals(sumber.getId())) {
            resetFormProduk();
            lblStatusBar.setText("Form produk direset.");
        }
    }

    @FXML
    private void handleKeyFormProduk(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            prosesTambahProduk();
        }
    }

    private void prosesTambahProduk() {
        bersihkanErrorProduk();
        boolean valid = true;

        String nama = tfNamaProduk.getText().trim();
        String teksHarga = tfHarga.getText().trim();
        String kategori = cbKategori.getValue();
        LocalDate tanggal = dpTanggalMasuk.getValue();
        String khusus = tfAtributKhusus.getText().trim();
        String catatan = taCatatan.getText().trim();

        if (nama.isEmpty()) {
            setErrorField(tfNamaProduk, lblErrorNama, "Nama produk wajib diisi.");
            valid = false;
        } else if (nama.length() < 3) {
            setErrorField(tfNamaProduk, lblErrorNama, "Nama produk minimal 3 karakter.");
            valid = false;
        }

        if (teksHarga.isEmpty()) {
            setErrorField(tfHarga, lblErrorHarga, "Harga wajib diisi.");
            valid = false;
        }

        if (kategori == null) {
            cbKategori.setStyle("-fx-border-color: #dc2626;");
            lblErrorKategori.setText("Pilih kategori terlebih dahulu.");
            valid = false;
        }

        if (tanggal == null) {
            dpTanggalMasuk.setStyle("-fx-border-color: #dc2626;");
            lblErrorTanggal.setText("Tanggal masuk wajib dipilih.");
            valid = false;
        } else if (tanggal.isAfter(LocalDate.now())) {
            dpTanggalMasuk.setStyle("-fx-border-color: #dc2626;");
            lblErrorTanggal.setText("Tanggal tidak boleh melebihi hari ini.");
            valid = false;
        }

        if (khusus.isEmpty()) {
            setErrorField(tfAtributKhusus, lblErrorKhusus, "Kolom ini wajib diisi.");
            valid = false;
        }

        if (!valid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Gagal",
                    "Periksa kembali isian yang ditandai warna merah.");
            return;
        }

        try {
            int harga = Integer.parseInt(teksHarga);
            if (harga <= 0) {
                throw new DataTokoException("Harga produk harus lebih besar dari 0.");
            }

            Produk produkBaru;
            if (rbBuketBunga.isSelected()) {
                produkBaru = new BuketBunga(nama, harga, khusus, 10);
            } else if (rbBuketSnack.isSelected()) {
                int jumlahSnack = Integer.parseInt(khusus);
                if (jumlahSnack <= 0) {
                    throw new DataTokoException("Jumlah snack harus lebih dari 0.");
                }
                String ukuran = catatan.isEmpty() ? "Besar" : catatan;
                produkBaru = new BuketSnack(nama, harga, jumlahSnack, ukuran);
            } else {
                String ucapan = catatan.isEmpty() ? "Selamat & Sukses" : catatan;
                produkBaru = new BungaPapan(nama, harga, khusus, ucapan);
            }

            toko.tambahProduk(produkBaru);
            resetFormProduk();
            refreshTampilan();
            lblStatusBar.setText("Produk \"" + nama + "\" berhasil ditambahkan.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Berhasil",
                    "Produk \"" + nama + "\" berhasil disimpan.");
        } catch (NumberFormatException e) {
            setErrorField(tfHarga, lblErrorHarga, "Pastikan input numerik menggunakan angka bulat yang valid.");
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Tipe Data",
                    "Input angka tidak valid: " + e.getMessage());
        } catch (IllegalArgumentException | DataTokoException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Validasi / Aturan Bisnis", e.getMessage());
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Sistem",
                    "Terjadi kesalahan: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleLiveSearch(KeyEvent event) {
        muatListProduk(tfCariProduk.getText());
        lblStatusBar.setText("Filter pencarian: \"" + tfCariProduk.getText() + "\"");
    }

    @FXML
    private void handleKlikDaftarProduk(MouseEvent event) {
        int idx = lvProduk.getSelectionModel().getSelectedIndex();
        if (idx < 0 || idx >= indeksTampil.size()) {
            return;
        }
        Produk terpilih = toko.getDaftarProduk().get(indeksTampil.get(idx));

        if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Detail Produk",
                    terpilih.toString());
        } else if (event.getButton() == MouseButton.SECONDARY) {
            lblStatusBar.setText(String.format("Klik kanan pada '%s' di koordinat (%.0f, %.0f)",
                    terpilih.toString(), event.getX(), event.getY()));
        }
    }

    @FXML
    private void handleCariDialog(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Cari Produk", "Pencarian Nama Produk", "Masukkan kata kunci nama:", "");
        hasil.ifPresent(kata -> {
            if (kata.trim().isEmpty()) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Input Kosong",
                        "Kata kunci pencarian tidak boleh kosong.");
                return;
            }
            tfCariProduk.setText(kata.trim());
            muatListProduk(kata.trim());
        });
    }

    @FXML
    private void handleSetPrioritas(ActionEvent event) {
        int idx = lvProduk.getSelectionModel().getSelectedIndex();
        if (idx < 0 || idx >= indeksTampil.size()) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Dipilih",
                    "Pilih salah satu produk pada daftar terlebih dahulu.");
            return;
        }
        List<String> opsi = List.of("Normal", "Best Seller", "Limited");
        Optional<String> pilihan = DialogHelper.tampilkanPilihan(
                "Label Produk", "Atur Label Produk", "Pilih label:", "Best Seller", opsi);
        pilihan.ifPresent(label -> lblStatusBar.setText("Label [" + label + "] dipilih untuk item ke-" + (idx + 1)));
    }

    @FXML
    private void handleHapusProduk(ActionEvent event) {
        int idx = lvProduk.getSelectionModel().getSelectedIndex();
        if (idx < 0 || idx >= indeksTampil.size()) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Dipilih",
                    "Pilih produk yang ingin dihapus.");
            return;
        }
        int idxAsli = indeksTampil.get(idx);
        Produk target = toko.getDaftarProduk().get(idxAsli);
        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Hapus", "Hapus Produk",
                "Yakin ingin menghapus \"" + target.toString() + "\"?");
        if (setuju) {
            toko.getDaftarProduk().remove(idxAsli);
            refreshTampilan();
            lblStatusBar.setText("Produk berhasil dihapus.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Terhapus", "Data produk telah dihapus.");
        }
    }

    @FXML
    private void handleSimpanPelanggan(ActionEvent event) {
        bersihkanErrorPelanggan();
        boolean valid = true;

        String id = tfIdPelanggan.getText().trim().toUpperCase();
        String nama = tfNamaPelanggan.getText().trim();
        String hp = tfNoHp.getText().trim();

        if (id.isEmpty()) {
            setErrorField(tfIdPelanggan, lblErrorIdPlg, "ID pelanggan wajib diisi.");
            valid = false;
        } else if (!id.matches("^[A-Za-z]{3}\\d{3}$")) {
            setErrorField(tfIdPelanggan, lblErrorIdPlg, "Format ID harus 3 huruf + 3 angka (cth: PLG001).");
            valid = false;
        } else if (toko.isPelangganTerdaftar(id)) {
            setErrorField(tfIdPelanggan, lblErrorIdPlg, "ID pelanggan sudah terdaftar (duplikasi ditolak).");
            valid = false;
        }

        if (nama.isEmpty()) {
            setErrorField(tfNamaPelanggan, lblErrorNamaPlg, "Nama pelanggan wajib diisi.");
            valid = false;
        } else if (nama.length() < 3) {
            setErrorField(tfNamaPelanggan, lblErrorNamaPlg, "Nama minimal 3 karakter.");
            valid = false;
        }

        if (!hp.matches("^08\\d{8,11}$")) {
            setErrorField(tfNoHp, lblErrorHp, "No. HP harus diawali 08 dan terdiri dari 10-13 digit.");
            valid = false;
        }

        if (!valid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Pelanggan Gagal",
                    "Periksa kembali isian pelanggan yang berwarna merah.");
            return;
        }

        try {
            toko.tambahPelanggan(id, new DataPelanggan(nama, hp));
            tfIdPelanggan.clear();
            tfNamaPelanggan.clear();
            tfNoHp.clear();
            refreshTampilan();
            lblStatusBar.setText("Pelanggan \"" + nama + "\" berhasil ditambahkan.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Sukses", "Pelanggan berhasil disimpan.");
        } catch (DataTokoException e) {
            setErrorField(tfIdPelanggan, lblErrorIdPlg, e.getMessage());
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Menambah Pelanggan", e.getMessage());
        }
    }

    @FXML
    private void handleUbahNamaToko(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Ubah Nama Toko", "Pembaruan Identitas",
                "Masukkan nama toko baru:", lblJudulToko.getText());
        hasil.ifPresent(namaBaru -> {
            if (namaBaru.trim().length() < 3) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Terlalu Pendek",
                        "Nama toko minimal 3 karakter.");
                return;
            }
            lblJudulToko.setText(namaBaru.trim().toUpperCase());
            lblStatusBar.setText("Nama toko diubah menjadi: " + namaBaru.trim());
        });
    }

    @FXML
    private void handleSimpanData(ActionEvent event) {
        try {
            toko.simpanDataKeFile();
            lblStatusBar.setText("Data berhasil disimpan ke file.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Tersimpan",
                    "Data toko berhasil disimpan.");
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Simpan", e.getMessage());
        }
    }

    private void refreshTampilan() {
        if (toko == null) return;
        muatListProduk(tfCariProduk != null ? tfCariProduk.getText() : "");
        lvPelanggan.getItems().clear();
        for (DataPelanggan p : toko.getDaftarPelanggan()) {
            lvPelanggan.getItems().add(p.toString());
        }
        lblStatistik.setText("Produk: " + toko.getDaftarProduk().size()
                + " | Pelanggan: " + toko.getDaftarPelanggan().size());
    }

    private void muatListProduk(String filter) {
        if (toko == null) return;
        lvProduk.getItems().clear();
        indeksTampil.clear();
        String kunci = (filter == null) ? "" : filter.trim().toLowerCase();
        List<Produk> daftar = toko.getDaftarProduk();
        for (int i = 0; i < daftar.size(); i++) {
            Produk p = daftar.get(i);
            if (kunci.isEmpty() || p.toString().toLowerCase().contains(kunci)) {
                lvProduk.getItems().add((indeksTampil.size() + 1) + ". " + p.toString());
                indeksTampil.add(i);
            }
        }
    }

    private void resetFormProduk() {
        tfNamaProduk.clear();
        tfHarga.clear();
        cbKategori.getSelectionModel().clearSelection();
        dpTanggalMasuk.setValue(LocalDate.now());
        tfAtributKhusus.clear();
        taCatatan.clear();
        chkTersedia.setSelected(true);
        bersihkanErrorProduk();
    }

    private void setErrorField(TextField field, Label lblError, String pesan) {
        field.setStyle("-fx-border-color: #dc2626;");
        lblError.setText(pesan);
    }

    private void bersihkanErrorProduk() {
        tfNamaProduk.setStyle("");
        lblErrorNama.setText("");
        tfHarga.setStyle("");
        lblErrorHarga.setText("");
        cbKategori.setStyle("");
        lblErrorKategori.setText("");
        dpTanggalMasuk.setStyle("");
        lblErrorTanggal.setText("");
        tfAtributKhusus.setStyle("");
        lblErrorKhusus.setText("");
    }

    private void bersihkanErrorPelanggan() {
        tfIdPelanggan.setStyle("");
        lblErrorIdPlg.setText("");
        tfNamaPelanggan.setStyle("");
        lblErrorNamaPlg.setText("");
        tfNoHp.setStyle("");
        lblErrorHp.setText("");
    }
}

