package com.mycompany.tokobunga.controller;

import com.mycompany.tokobunga.model.BuketBunga;
import com.mycompany.tokobunga.model.BuketSnack;
import com.mycompany.tokobunga.model.BungaPapan;
import com.mycompany.tokobunga.model.DataPelanggan;
import com.mycompany.tokobunga.model.DataTokoException;
import com.mycompany.tokobunga.model.Produk;
import com.mycompany.tokobunga.model.Toko;
import com.mycompany.tokobunga.model.TransaksiPenjualan;
import com.mycompany.tokobunga.view.DialogHelper;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.fxml.FXML;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;

/**
 * Mengatur interaksi tampilan pada halaman Dashboard aplikasi Toko Bunga,
 * memvalidasi masukan antarmuka, mendelegasikan proses ke {@link Toko},
 * serta menyinkronkan komponen View.
 */
public class DashboardController {

    private static final String GAYA_ERROR_FIELD = "-fx-border-color: #dc2626; -fx-border-width: 1.5;";
    private static final String WARNA_SUKSES = "#15803d";
    private static final String WARNA_ERROR = "#dc2626";
    private static final String WARNA_PERINGATAN = "#b45309";
    private static final String WARNA_INFO = "#334155";
    private static final String POLA_NAMA_PRODUK = "^[\\p{L}0-9 .,'&-]+$";
    private static final String POLA_HURUF_SPASI = "^[\\p{L} ]+$";
    private static final String POLA_NAMA_PELANGGAN = "^[\\p{L} .']+$";
    private static final String POLA_ID_PELANGGAN = "^PLG\\d{3}$";
    private static final String POLA_TELEPON_LOKAL = "^08\\d{8,11}$";

    private static final int HARGA_MINIMAL = 1000;
    private static final int HARGA_MAKSIMAL = 10_000_000;
    private static final int PANJANG_MINIMAL_NAMA = 3;
    private static final int PANJANG_MAKSIMAL_NAMA = 50;
    private static final int PANJANG_MINIMAL_UCAPAN = 5;
    private static final int PANJANG_MAKSIMAL_UCAPAN = 100;
    private static final int JUMLAH_ITEM_MINIMAL = 1;
    private static final int JUMLAH_ITEM_MAKSIMAL = 100;

    private static final List<String> DAFTAR_KATEGORI =
            List.of("Ulang Tahun", "Wisuda", "Pernikahan", "Duka Cita", "Anniversary", "Umum");

    private Toko toko;
    private Runnable onLogoutCallback;

    private final List<Integer> indeksTampil = new ArrayList<>();
    private final List<String> idPelangganCombo = new ArrayList<>();

    // --- ROOT, TOP & BOTTOM ---
    @FXML private BorderPane rootPane;
    @FXML private Label lblJudulToko;
    @FXML private Label lblPetugasAktif;
    @FXML private Label lblStatusBar;
    @FXML private Label lblStatistik;

    // --- TAB 1 : PRODUK ---
    @FXML private ToggleGroup tgJenisProduk;
    @FXML private RadioButton rbBuketBunga;
    @FXML private RadioButton rbBuketSnack;
    @FXML private RadioButton rbBungaPapan;

    @FXML private TextField tfNama;
    @FXML private Label lblErrorNama;
    @FXML private TextField tfHarga;
    @FXML private Label lblErrorHarga;
    @FXML private ComboBox<String> cbKategori;
    @FXML private Label lblErrorKategori;
    @FXML private DatePicker dpTanggalMasuk;
    @FXML private Label lblErrorTanggal;
    @FXML private Label lblKhusus1;
    @FXML private TextField tfKhusus1;
    @FXML private Label lblErrorKhusus1;
    @FXML private Label lblKhusus2;
    @FXML private TextField tfKhusus2;
    @FXML private Label lblErrorKhusus2;
    @FXML private TextArea taCatatan;
    @FXML private CheckBox chkTersedia;

    @FXML private TextField tfCariProduk;
    @FXML private ListView<String> lvProduk;

    // --- TAB 2 : PELANGGAN ---
    @FXML private TextField tfIdPelanggan;
    @FXML private Label lblErrorId;
    @FXML private TextField tfNamaPelanggan;
    @FXML private Label lblErrorNamaPelanggan;
    @FXML private TextField tfTelepon;
    @FXML private Label lblErrorTelepon;
    @FXML private CheckBox chkSetuju;
    @FXML private Label lblErrorSetuju;
    @FXML private ListView<String> lvPelanggan;

    // --- TAB 3 : TRANSAKSI & LOG ---
    @FXML private ComboBox<String> cbPelanggan;
    @FXML private Label lblErrorPelanggan;
    @FXML private ComboBox<String> cbProduk;
    @FXML private Label lblErrorProdukPesan;
    @FXML private TextField tfJumlah;
    @FXML private Label lblErrorJumlah;
    @FXML private Label lblEstimasi;
    @FXML private TextArea taLog;

    // =====================================================================
    // INISIALISASI
    // =====================================================================

    /**
     * Menginisialisasi komponen awal tampilan, daftar kategori, filter angka,
     * serta pintasan penyimpanan data pada Dashboard.
     */
    @FXML
    public void initialize() {
        cbKategori.getItems().addAll(DAFTAR_KATEGORI);
        dpTanggalMasuk.setValue(LocalDate.now());
        dpTanggalMasuk.setEditable(false);

        for (Label lbl : new Label[]{lblErrorNama, lblErrorHarga, lblErrorKategori, lblErrorTanggal,
                lblErrorKhusus1, lblErrorKhusus2, lblErrorId, lblErrorNamaPelanggan, lblErrorTelepon,
                lblErrorSetuju, lblErrorPelanggan, lblErrorProdukPesan, lblErrorJumlah}) {
            lbl.visibleProperty().bind(lbl.textProperty().isNotEmpty());
            lbl.managedProperty().bind(lbl.visibleProperty());
        }

        aturSelListWrap(lvProduk);
        aturSelListWrap(lvPelanggan);

        tfHarga.addEventFilter(KeyEvent.KEY_TYPED, this::handleKetikAngka);
        tfTelepon.addEventFilter(KeyEvent.KEY_TYPED, this::handleKetikAngka);
        tfJumlah.addEventFilter(KeyEvent.KEY_TYPED, this::handleKetikAngka);

        rootPane.setOnKeyPressed(event -> {
            if (event.isControlDown() && event.getCode() == KeyCode.S) {
                handleSimpanData();
                event.consume();
            }
        });
    }

    private void aturSelListWrap(ListView<String> listView) {
        listView.setCellFactory(lv -> {
            ListCell<String> sel = new ListCell<>() {
                @Override
                protected void updateItem(String item, boolean kosong) {
                    super.updateItem(item, kosong);
                    setText(kosong ? null : item);
                }
            };
            sel.setWrapText(true);
            sel.prefWidthProperty().bind(lv.widthProperty().subtract(24));
            return sel;
        });
    }

    /**
     * Menyuntikkan objek {@link Toko} beserta informasi petugas aktif dan aksi logout,
     * lalu menyegarkan seluruh tampilan Dashboard.
     *
     * @param tokoBunga objek model utama toko bunga
     * @param namaPetugas nama atau username petugas yang sedang login
     * @param onLogout callback yang dijalankan saat kembali ke halaman login
     */
    public void initData(Toko tokoBunga, String namaPetugas, Runnable onLogout) {
        this.toko = tokoBunga;
        this.onLogoutCallback = onLogout;
        if (lblJudulToko != null) {
            lblJudulToko.setText(toko.getNamaToko().toUpperCase());
        }
        lblPetugasAktif.setText("Petugas: " + namaPetugas);
        refreshSemuaTampilan();
        setStatus("Berhasil login sebagai " + namaPetugas + ".", WARNA_SUKSES);
    }

    // =====================================================================
    // TAB 1 : PRODUK
    // =====================================================================

    @FXML
    private void handlePilihJenis(ActionEvent event) {
        if (rbBuketBunga.isSelected()) {
            lblKhusus1.setText("Jenis Bunga:");
            tfKhusus1.setPromptText("Contoh: Mawar Merah");
            lblKhusus2.setText("Jumlah Bunga (1-100):");
            tfKhusus2.setPromptText("Contoh: 10");
        } else if (rbBuketSnack.isSelected()) {
            lblKhusus1.setText("Jumlah Snack (1-100):");
            tfKhusus1.setPromptText("Contoh: 8");
            lblKhusus2.setText("Ukuran (Kecil/Besar):");
            tfKhusus2.setPromptText("Kecil atau Besar");
        } else {
            lblKhusus1.setText("Ukuran (Kecil/Sedang/Besar):");
            tfKhusus1.setPromptText("Kecil, Sedang, atau Besar");
            lblKhusus2.setText("Ucapan (5-100 karakter):");
            tfKhusus2.setPromptText("Contoh: Selamat Ulang Tahun");
        }
        tfKhusus1.clear();
        tfKhusus2.clear();
        bersihkanErrorProduk();
        setStatus("Jenis produk dipilih: " + jenisTerpilih() + ".", WARNA_INFO);
    }

    @FXML
    private void handleAksiProduk(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnTambahProduk".equals(sumber.getId())) {
            prosesTambahProduk();
        } else if ("btnResetProduk".equals(sumber.getId())) {
            resetFormProduk();
            setStatus("Form produk dibersihkan.", WARNA_INFO);
        }
    }

    @FXML
    private void handleKeyFormProduk(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            prosesTambahProduk();
        } else if (event.getCode() == KeyCode.ESCAPE) {
            resetFormProduk();
            setStatus("Shortcut [ESC]: form produk direset.", WARNA_INFO);
            event.consume();
        }
    }

    private void handleKetikAngka(KeyEvent event) {
        String karakter = event.getCharacter();
        if (!karakter.isEmpty() && !Character.isISOControl(karakter.charAt(0))
                && !Character.isDigit(karakter.charAt(0))) {
            event.consume();
            Control sumber = (Control) event.getSource();
            setStatus("Kolom '" + sumber.getId() + "' hanya menerima angka (karakter ditolak).", WARNA_PERINGATAN);
        }
    }

    private void prosesTambahProduk() {
        if (!validasiFormProduk()) {
            return;
        }

        String jenis = jenisTerpilih();
        String nama = tfNama.getText().trim();
        String teksHarga = tfHarga.getText().trim();
        String kategori = cbKategori.getValue();
        LocalDate tanggal = dpTanggalMasuk.getValue();
        String k1 = tfKhusus1.getText().trim();
        String k2 = tfKhusus2.getText().trim();

        try {
            int harga = Integer.parseInt(teksHarga);
            Produk produkBaru = buatProduk(jenis, nama, harga, k1, k2);
            produkBaru.setKategori(kategori);
            produkBaru.setTanggalMasuk(tanggal);
            produkBaru.setCatatan(taCatatan.getText().trim());
            produkBaru.setTersedia(chkTersedia.isSelected());

            toko.tambahProduk(produkBaru);
            resetFormProduk();
            refreshSemuaTampilan();

            setStatus("Sukses: produk \"" + nama + "\" berhasil ditambahkan.", WARNA_SUKSES);
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Berhasil",
                    "Produk \"" + nama + "\" berhasil ditambahkan ke " + toko.getNamaToko() + ".");
        } catch (NumberFormatException e) {
            setErrorField(tfHarga, lblErrorHarga, "Harga tidak dapat dikonversi menjadi angka.");
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Tipe Data",
                    "NumberFormatException Terdeteksi", e.getMessage());
        } catch (DataTokoException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Aturan Bisnis Dilanggar", e.getMessage());
            setStatus("Error: " + e.getMessage(), WARNA_ERROR);
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Sistem",
                    "Gagal Menambahkan Produk", e.getMessage());
            setStatus("Error: " + e.getMessage(), WARNA_ERROR);
        }
    }

    private boolean validasiFormProduk() {
        bersihkanErrorProduk();
        boolean valid = true;
        boolean adaKesalahanTipe = false;

        String jenis = jenisTerpilih();
        String nama = tfNama.getText().trim();
        String teksHarga = tfHarga.getText().trim();
        String kategori = cbKategori.getValue();
        LocalDate tanggal = dpTanggalMasuk.getValue();
        String k1 = tfKhusus1.getText().trim();
        String k2 = tfKhusus2.getText().trim();

        valid &= validasiFieldUmumProduk(nama, teksHarga, kategori, tanggal);
        if (teksHarga.isEmpty() || !lblErrorHarga.getText().isEmpty()) {
            adaKesalahanTipe |= lblErrorHarga.getText().contains("angka bulat");
        }
        adaKesalahanTipe |= validasiFieldKhususProduk(jenis, k1, k2);

        valid &= lblErrorNama.getText().isEmpty() && lblErrorHarga.getText().isEmpty()
                && lblErrorKategori.getText().isEmpty() && lblErrorTanggal.getText().isEmpty()
                && lblErrorKhusus1.getText().isEmpty() && lblErrorKhusus2.getText().isEmpty();

        if (!valid) {
            if (adaKesalahanTipe) {
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Tipe Data",
                        "NumberFormatException Terdeteksi",
                        "Kolom harga / jumlah hanya boleh berisi angka bulat yang valid.");
            } else {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Gagal",
                        "Data Produk Belum Lengkap",
                        "Periksa kembali kolom yang ditandai merah sebelum menyimpan.");
            }
            setStatus("Gagal: terdapat kolom yang belum valid.", WARNA_ERROR);
        }
        return valid;
    }

    private boolean validasiFieldUmumProduk(String nama, String teksHarga, String kategori, LocalDate tanggal) {
        boolean valid = true;

        if (nama.isEmpty()) {
            setErrorField(tfNama, lblErrorNama, "Nama produk wajib diisi.");
            valid = false;
        } else if (nama.length() < PANJANG_MINIMAL_NAMA) {
            setErrorField(tfNama, lblErrorNama, "Nama produk minimal " + PANJANG_MINIMAL_NAMA + " karakter.");
            valid = false;
        } else if (nama.length() > PANJANG_MAKSIMAL_NAMA) {
            setErrorField(tfNama, lblErrorNama, "Nama produk maksimal " + PANJANG_MAKSIMAL_NAMA + " karakter.");
            valid = false;
        } else if (!nama.matches(POLA_NAMA_PRODUK)) {
            setErrorField(tfNama, lblErrorNama, "Nama hanya boleh huruf, angka, spasi, dan tanda . , ' & -");
            valid = false;
        } else if (toko.isNamaProdukTerdaftar(nama)) {
            setErrorField(tfNama, lblErrorNama, "Nama produk \"" + nama + "\" sudah terdaftar (duplikasi ditolak).");
            valid = false;
        }

        if (teksHarga.isEmpty()) {
            setErrorField(tfHarga, lblErrorHarga, "Harga dasar wajib diisi.");
            valid = false;
        } else {
            try {
                int harga = Integer.parseInt(teksHarga);
                if (harga < HARGA_MINIMAL || harga > HARGA_MAKSIMAL) {
                    setErrorField(tfHarga, lblErrorHarga, "Harga harus antara Rp1.000 dan Rp10.000.000.");
                    valid = false;
                }
            } catch (NumberFormatException e) {
                setErrorField(tfHarga, lblErrorHarga, "Harga harus berupa angka bulat (maks. 10 digit).");
                valid = false;
            }
        }

        if (kategori == null) {
            setErrorField(cbKategori, lblErrorKategori, "Silakan pilih salah satu kategori acara.");
            valid = false;
        }
        if (tanggal == null) {
            setErrorField(dpTanggalMasuk, lblErrorTanggal, "Tanggal masuk wajib dipilih.");
            valid = false;
        } else if (tanggal.isAfter(LocalDate.now())) {
            setErrorField(dpTanggalMasuk, lblErrorTanggal, "Tanggal masuk tidak boleh melebihi hari ini.");
            valid = false;
        }

        return valid;
    }

    private boolean validasiFieldKhususProduk(String jenis, String k1, String k2) {
        boolean adaKesalahanTipe = false;

        if ("Buket Bunga".equals(jenis)) {
            if (k1.length() < PANJANG_MINIMAL_NAMA) {
                setErrorField(tfKhusus1, lblErrorKhusus1, k1.isEmpty()
                        ? "Jenis bunga wajib diisi." : "Jenis bunga minimal " + PANJANG_MINIMAL_NAMA + " karakter.");
            } else if (!k1.matches(POLA_HURUF_SPASI)) {
                setErrorField(tfKhusus1, lblErrorKhusus1, "Jenis bunga hanya boleh berisi huruf dan spasi.");
            }
            adaKesalahanTipe |= !validasiAngkaRentang(
                    tfKhusus2, lblErrorKhusus2, k2, "Jumlah bunga", JUMLAH_ITEM_MINIMAL, JUMLAH_ITEM_MAKSIMAL);
        } else if ("Buket Snack".equals(jenis)) {
            adaKesalahanTipe |= !validasiAngkaRentang(
                    tfKhusus1, lblErrorKhusus1, k1, "Jumlah snack", JUMLAH_ITEM_MINIMAL, JUMLAH_ITEM_MAKSIMAL);
            if (k2.isEmpty()) {
                setErrorField(tfKhusus2, lblErrorKhusus2, "Ukuran wajib diisi.");
            } else if (!k2.equalsIgnoreCase("Kecil") && !k2.equalsIgnoreCase("Besar")) {
                setErrorField(tfKhusus2, lblErrorKhusus2, "Ukuran harus Kecil atau Besar.");
            }
        } else {
            if (k1.isEmpty()) {
                setErrorField(tfKhusus1, lblErrorKhusus1, "Ukuran wajib diisi.");
            } else if (!k1.equalsIgnoreCase("Kecil") && !k1.equalsIgnoreCase("Sedang")
                    && !k1.equalsIgnoreCase("Besar")) {
                setErrorField(tfKhusus1, lblErrorKhusus1, "Ukuran harus Kecil, Sedang, atau Besar.");
            }
            if (k2.length() < PANJANG_MINIMAL_UCAPAN || k2.length() > PANJANG_MAKSIMAL_UCAPAN) {
                setErrorField(tfKhusus2, lblErrorKhusus2, k2.isEmpty()
                        ? "Ucapan wajib diisi."
                        : "Ucapan harus " + PANJANG_MINIMAL_UCAPAN + " sampai " + PANJANG_MAKSIMAL_UCAPAN + " karakter.");
            }
        }

        return adaKesalahanTipe;
    }

    private Produk buatProduk(String jenis, String nama, int harga, String k1, String k2)
            throws DataTokoException {
        switch (jenis) {
            case "Buket Bunga":
                return new BuketBunga(nama, harga, k1, Integer.parseInt(k2));
            case "Buket Snack":
                return new BuketSnack(nama, harga, Integer.parseInt(k1), kapital(k2));
            case "Bunga Papan":
                return new BungaPapan(nama, harga, kapital(k1), k2);
            default:
                throw new DataTokoException("Jenis produk '" + jenis + "' tidak dikenali.");
        }
    }

    private boolean validasiAngkaRentang(TextField field, Label labelError, String teks,
                                         String namaKolom, int min, int maks) {
        if (teks.isEmpty()) {
            setErrorField(field, labelError, namaKolom + " wajib diisi.");
            return true;
        }
        try {
            int nilai = Integer.parseInt(teks);
            if (nilai < min || nilai > maks) {
                setErrorField(field, labelError, namaKolom + " harus antara " + min + " dan " + maks + ".");
            }
            return true;
        } catch (NumberFormatException e) {
            setErrorField(field, labelError, namaKolom + " harus berupa angka bulat.");
            return false;
        }
    }

    @FXML
    private void handleLiveSearch(KeyEvent event) {
        muatListProduk(tfCariProduk.getText());
        setStatus("Filter aktif: \"" + tfCariProduk.getText() + "\" (" + lvProduk.getItems().size()
                + " produk cocok).", WARNA_INFO);
    }

    @FXML
    private void handleKlikDaftarProduk(MouseEvent event) {
        int idxList = lvProduk.getSelectionModel().getSelectedIndex();
        if (idxList < 0 || idxList >= indeksTampil.size()) {
            return;
        }

        Produk terpilih = toko.getDaftarProduk().get(indeksTampil.get(idxList));

        if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Detail Produk",
                    terpilih.getNama(), terpilih.getDetailLengkap());
        } else if (event.getButton() == MouseButton.SECONDARY) {
            setStatus(String.format("Klik kanan pada '%s' di koordinat (%.0f, %.0f) - gunakan tombol di bawah "
                    + "untuk ubah kategori / hapus.", terpilih.getNama(), event.getX(), event.getY()), WARNA_INFO);
        }
    }

    @FXML
    private void handleCariExact(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Cari Nama Tepat", "Pencarian Produk",
                "Masukkan nama lengkap produk:", "");

        hasil.ifPresent(namaCari -> {
            if (namaCari.trim().isEmpty()) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Input Kosong",
                        "Nama produk yang dicari tidak boleh kosong.");
                return;
            }
            try {
                Produk ditemukan = toko.cariProduk(namaCari);
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Produk Ditemukan",
                        ditemukan.getNama(), ditemukan.getDetailLengkap());
            } catch (DataTokoException e) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Tidak Ditemukan",
                        "Custom Exception Tertangkap", e.getMessage());
            }
        });
    }

    @FXML
    private void handleUbahKategori(ActionEvent event) {
        int idxList = lvProduk.getSelectionModel().getSelectedIndex();
        if (idxList < 0 || idxList >= indeksTampil.size()) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Dipilih",
                    "Pilih produk pada daftar terlebih dahulu.");
            return;
        }
        Produk target = toko.getDaftarProduk().get(indeksTampil.get(idxList));

        Optional<String> hasil = DialogHelper.tampilkanPilihan(
                "Ubah Kategori Acara", "Produk: " + target.getNama(),
                "Pilih kategori baru:", target.getKategori(), cbKategori.getItems());

        hasil.ifPresent(kategoriBaru -> {
            target.setKategori(kategoriBaru);
            refreshSemuaTampilan();
            setStatus("Kategori \"" + target.getNama() + "\" diubah menjadi " + kategoriBaru + ".", WARNA_SUKSES);
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Kategori Diperbarui",
                    "Kategori \"" + target.getNama() + "\" sekarang: " + kategoriBaru + ".");
        });
    }

    @FXML
    private void handleHapusProduk(ActionEvent event) {
        int idxList = lvProduk.getSelectionModel().getSelectedIndex();
        if (idxList < 0 || idxList >= indeksTampil.size()) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Dipilih",
                    "Pilih produk yang ingin dihapus dari daftar terlebih dahulu.");
            return;
        }
        int idxAsli = indeksTampil.get(idxList);
        Produk target = toko.getDaftarProduk().get(idxAsli);

        boolean setuju = DialogHelper.tampilkanKonfirmasi("Konfirmasi Penghapusan",
                "Hapus Produk: " + target.getNama(),
                "Apakah Anda yakin ingin menghapus produk ini secara permanen?");

        if (setuju) {
            try {
                toko.hapusProduk(idxAsli);
                refreshSemuaTampilan();
                setStatus("Produk \"" + target.getNama() + "\" telah dihapus.", WARNA_SUKSES);
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Terhapus", "Data produk berhasil dihapus.");
            } catch (DataTokoException e) {
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Menghapus", e.getMessage());
            }
        } else {
            setStatus("Penghapusan dibatalkan.", WARNA_INFO);
        }
    }

    // =====================================================================
    // TAB 2 : PELANGGAN
    // =====================================================================

    @FXML
    private void handleAksiPelanggan(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnResetPelanggan".equals(sumber.getId())) {
            resetFormPelanggan();
            setStatus("Form pelanggan dibersihkan.", WARNA_INFO);
            return;
        }

        if (!validasiFormPelanggan()) {
            return;
        }

        String id = tfIdPelanggan.getText().trim().toUpperCase();
        String nama = tfNamaPelanggan.getText().trim();
        String telepon = tfTelepon.getText().trim();

        try {
            toko.tambahPelanggan(id, new DataPelanggan(nama, telepon));
            resetFormPelanggan();
            refreshSemuaTampilan();
            setStatus("Pelanggan baru terdaftar: " + nama + " (" + id + ").", WARNA_SUKSES);
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Pendaftaran Sukses",
                    "Pelanggan " + nama + " berhasil didaftarkan dengan ID " + id + ".");
        } catch (DataTokoException e) {
            setErrorField(tfIdPelanggan, lblErrorId, e.getMessage());
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Mendaftarkan", e.getMessage());
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Sistem", e.getMessage());
            setStatus("Error: " + e.getMessage(), WARNA_ERROR);
        }
    }

    private boolean validasiFormPelanggan() {
        bersihkanErrorPelanggan();
        boolean valid = true;

        String id = tfIdPelanggan.getText().trim().toUpperCase();
        String nama = tfNamaPelanggan.getText().trim();
        String telepon = tfTelepon.getText().trim();

        if (id.isEmpty()) {
            setErrorField(tfIdPelanggan, lblErrorId, "ID pelanggan wajib diisi.");
            valid = false;
        } else if (!id.matches(POLA_ID_PELANGGAN)) {
            setErrorField(tfIdPelanggan, lblErrorId, "Format ID harus PLG diikuti 3 angka (contoh: PLG004).");
            valid = false;
        } else if (toko.isIdPelangganTerdaftar(id)) {
            setErrorField(tfIdPelanggan, lblErrorId, "ID " + id + " sudah terdaftar (duplikasi ditolak).");
            valid = false;
        }

        if (nama.isEmpty()) {
            setErrorField(tfNamaPelanggan, lblErrorNamaPelanggan, "Nama lengkap wajib diisi.");
            valid = false;
        } else if (nama.length() < PANJANG_MINIMAL_NAMA) {
            setErrorField(tfNamaPelanggan, lblErrorNamaPelanggan, "Nama minimal " + PANJANG_MINIMAL_NAMA + " karakter.");
            valid = false;
        } else if (!nama.matches(POLA_NAMA_PELANGGAN)) {
            setErrorField(tfNamaPelanggan, lblErrorNamaPelanggan, "Nama hanya boleh berisi huruf dan spasi.");
            valid = false;
        }

        if (telepon.isEmpty()) {
            setErrorField(tfTelepon, lblErrorTelepon, "Nomor telepon wajib diisi.");
            valid = false;
        } else if (!telepon.matches(POLA_TELEPON_LOKAL)) {
            setErrorField(tfTelepon, lblErrorTelepon, "Format tidak valid: harus diawali 08 dan 10-13 digit.");
            valid = false;
        }

        if (!chkSetuju.isSelected()) {
            lblErrorSetuju.setText("Centang konfirmasi sebelum mendaftarkan pelanggan.");
            valid = false;
        }

        if (!valid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Pelanggan Gagal",
                    "Periksa kembali ID, nama, telepon, dan centang konfirmasi.");
            setStatus("Gagal: data pelanggan belum valid.", WARNA_ERROR);
        }
        return valid;
    }

    // =====================================================================
    // TAB 3 : TRANSAKSI & LOG FILE I/O
    // =====================================================================

    @FXML
    private void handleEstimasi(Event event) {
        int idxProduk = cbProduk.getSelectionModel().getSelectedIndex();
        String teks = tfJumlah.getText() == null ? "" : tfJumlah.getText().trim();
        if (idxProduk < 0 || idxProduk >= toko.getDaftarProduk().size() || teks.isEmpty()) {
            lblEstimasi.setText("Estimasi total: -");
            return;
        }
        try {
            int jumlah = Integer.parseInt(teks);
            Produk p = toko.getDaftarProduk().get(idxProduk);
            lblEstimasi.setText(String.format("Estimasi total: Rp%,d", (long) p.hitungHarga() * jumlah));
        } catch (NumberFormatException e) {
            lblEstimasi.setText("Estimasi total: (jumlah tidak valid)");
        }
    }

    @FXML
    private void handleProsesPesan(ActionEvent event) {
        lblErrorPelanggan.setText("");
        lblErrorProdukPesan.setText("");
        lblErrorJumlah.setText("");
        cbPelanggan.setStyle("");
        cbProduk.setStyle("");
        tfJumlah.setStyle("");

        boolean valid = true;
        int idxPelanggan = cbPelanggan.getSelectionModel().getSelectedIndex();
        int idxProduk = cbProduk.getSelectionModel().getSelectedIndex();
        String teksJumlah = tfJumlah.getText().trim();
        int jumlah = 0;

        if (idxPelanggan < 0) {
            setErrorField(cbPelanggan, lblErrorPelanggan, "Pilih pelanggan terlebih dahulu.");
            valid = false;
        }
        if (idxProduk < 0) {
            setErrorField(cbProduk, lblErrorProdukPesan, "Pilih produk terlebih dahulu.");
            valid = false;
        }
        if (teksJumlah.isEmpty()) {
            setErrorField(tfJumlah, lblErrorJumlah, "Jumlah pesanan wajib diisi.");
            valid = false;
        } else {
            try {
                jumlah = Integer.parseInt(teksJumlah);
                if (jumlah < JUMLAH_ITEM_MINIMAL || jumlah > JUMLAH_ITEM_MAKSIMAL) {
                    setErrorField(tfJumlah, lblErrorJumlah,
                            "Jumlah harus antara " + JUMLAH_ITEM_MINIMAL + " dan " + JUMLAH_ITEM_MAKSIMAL + ".");
                    valid = false;
                }
            } catch (NumberFormatException e) {
                setErrorField(tfJumlah, lblErrorJumlah, "Jumlah harus berupa angka bulat.");
                valid = false;
            }
        }

        if (!valid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Form Belum Lengkap",
                    "Lengkapi pelanggan, produk, dan jumlah pesanan dengan benar.");
            return;
        }

        try {
            DataPelanggan pelanggan = toko.cariPelanggan(idPelangganCombo.get(idxPelanggan));
            Produk produk = toko.getProduk(idxProduk + 1);

            if (!produk.isTersedia()) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Produk Tidak Tersedia",
                        "Produk \"" + produk.getNama() + "\" berstatus tidak tersedia untuk dipesan.");
                return;
            }

            String struk = new TransaksiPenjualan().prosesPesanGUI(pelanggan, produk, jumlah);
            taLog.setText(toko.bacaLogTransaksiTeks());
            tfJumlah.clear();
            lblEstimasi.setText("Estimasi total: -");
            setStatus("Transaksi untuk " + pelanggan.getNama() + " berhasil dicatat.", WARNA_SUKSES);
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Struk Pemesanan",
                    "Transaksi Berhasil Dicatat", struk);
        } catch (DataTokoException e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Pemesanan Ditolak", e.getMessage());
            setStatus("Gagal: " + e.getMessage(), WARNA_ERROR);
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Sistem", e.getMessage());
            setStatus("Error: " + e.getMessage(), WARNA_ERROR);
        }
    }

    @FXML
    private void handleMuatLog(ActionEvent event) {
        taLog.setText(toko.bacaLogTransaksiTeks());
        setStatus("File log transaksi berhasil dimuat ulang.", WARNA_INFO);
    }

    // =====================================================================
    // NAVBAR & PERSISTENSI
    // =====================================================================

    @FXML
    private void handleUbahNamaToko(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Ubah Nama Toko", "Pembaruan Identitas Toko",
                "Masukkan nama toko baru:", toko.getNamaToko());

        hasil.ifPresent(namaBaru -> {
            try {
                toko.setNamaToko(namaBaru);
                if (lblJudulToko != null) {
                    lblJudulToko.setText(toko.getNamaToko().toUpperCase());
                }
                setStatus("Nama toko diubah menjadi: " + toko.getNamaToko(), WARNA_SUKSES);
            } catch (IllegalArgumentException e) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Nama Tidak Valid", e.getMessage());
            }
        });
    }

    @FXML
    public void handleSimpanData() {
        try {
            toko.simpanDataKeFile();
            setStatus("Data berhasil disimpan ke berkas persisten.", WARNA_SUKSES);
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Penyimpanan Berhasil",
                    "Seluruh data produk dan pelanggan telah disimpan ke berkas.");
        } catch (IOException e) {
            setStatus("Gagal menyimpan data: " + e.getMessage(), WARNA_ERROR);
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Menyimpan",
                    "Terjadi kesalahan saat menulis berkas data.", e.getMessage());
        }
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Logout", "Keluar dari Dashboard?",
                "Data akan disimpan otomatis sebelum kembali ke halaman Login. Lanjutkan?");
        if (setuju && onLogoutCallback != null) {
            try {
                toko.simpanDataKeFile();
            } catch (IOException e) {
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Peringatan Simpan Data",
                        "Gagal menyimpan otomatis saat logout.", e.getMessage());
            }
            onLogoutCallback.run();
        }
    }

    // =====================================================================
    // HELPER TAMPILAN & FORM
    // =====================================================================

    private void refreshSemuaTampilan() {
        muatListProduk(tfCariProduk == null ? "" : tfCariProduk.getText());

        lvPelanggan.getItems().clear();
        cbPelanggan.getItems().clear();
        idPelangganCombo.clear();
        for (String id : toko.getDaftarIdPelanggan()) {
            try {
                DataPelanggan p = toko.cariPelanggan(id);
                String baris = id + " - " + p.getNama() + " (" + p.getNomorTelepon() + ")";
                lvPelanggan.getItems().add(baris);
                cbPelanggan.getItems().add(baris);
                idPelangganCombo.add(id);
            } catch (DataTokoException e) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Data Pelanggan Tidak Ditemukan",
                        "Gagal memuat pelanggan dengan ID " + id + ".", e.getMessage());
            }
        }

        cbProduk.getItems().clear();
        for (Produk p : toko.getDaftarProduk()) {
            cbProduk.getItems().add(p.getNama() + " - Rp" + p.hitungHarga());
        }

        taLog.setText(toko.bacaLogTransaksiTeks());
        lblStatistik.setText("Produk: " + toko.getJumlahProduk()
                + " | Pelanggan: " + toko.getJumlahPelanggan());
    }

    private void muatListProduk(String filter) {
        lvProduk.getItems().clear();
        indeksTampil.clear();
        String kunci = (filter == null) ? "" : filter.trim().toLowerCase();
        List<Produk> semua = toko.getDaftarProduk();
        for (int i = 0; i < semua.size(); i++) {
            Produk p = semua.get(i);
            if (kunci.isEmpty() || p.getNama().toLowerCase().contains(kunci)) {
                lvProduk.getItems().add((indeksTampil.size() + 1) + ". " + p.getInfoTeks()
                        + " [" + p.getKategori() + "]");
                indeksTampil.add(i);
            }
        }
    }

    private String jenisTerpilih() {
        if (rbBuketSnack.isSelected()) {
            return "Buket Snack";
        }
        if (rbBungaPapan.isSelected()) {
            return "Bunga Papan";
        }
        return "Buket Bunga";
    }

    private String kapital(String teks) {
        if (teks == null || teks.isEmpty()) {
            return teks;
        }
        return teks.substring(0, 1).toUpperCase() + teks.substring(1).toLowerCase();
    }

    private void setStatus(String pesan, String warna) {
        lblStatusBar.setText(pesan);
        lblStatusBar.setStyle("-fx-text-fill: " + warna + ";");
    }

    private void setErrorField(Control field, Label labelError, String pesan) {
        field.setStyle(GAYA_ERROR_FIELD);
        labelError.setText(pesan);
    }

    private void bersihkanErrorProduk() {
        tfNama.setStyle("");
        lblErrorNama.setText("");
        tfHarga.setStyle("");
        lblErrorHarga.setText("");
        cbKategori.setStyle("");
        lblErrorKategori.setText("");
        dpTanggalMasuk.setStyle("");
        lblErrorTanggal.setText("");
        tfKhusus1.setStyle("");
        lblErrorKhusus1.setText("");
        tfKhusus2.setStyle("");
        lblErrorKhusus2.setText("");
    }

    private void resetFormProduk() {
        bersihkanErrorProduk();
        tfNama.clear();
        tfHarga.clear();
        cbKategori.setValue(null);
        dpTanggalMasuk.setValue(LocalDate.now());
        tfKhusus1.clear();
        tfKhusus2.clear();
        taCatatan.clear();
        chkTersedia.setSelected(true);
    }

    private void bersihkanErrorPelanggan() {
        tfIdPelanggan.setStyle("");
        lblErrorId.setText("");
        tfNamaPelanggan.setStyle("");
        lblErrorNamaPelanggan.setText("");
        tfTelepon.setStyle("");
        lblErrorTelepon.setText("");
        lblErrorSetuju.setText("");
    }

    private void resetFormPelanggan() {
        bersihkanErrorPelanggan();
        tfIdPelanggan.clear();
        tfNamaPelanggan.clear();
        tfTelepon.clear();
        chkSetuju.setSelected(false);
    }
}