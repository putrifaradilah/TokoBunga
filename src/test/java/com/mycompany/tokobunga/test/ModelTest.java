package com.mycompany.tokobunga.test;

import com.mycompany.tokobunga.model.BuketBunga;
import com.mycompany.tokobunga.model.DataPelanggan;
import com.mycompany.tokobunga.model.DataTokoException;
import com.mycompany.tokobunga.model.Produk;
import com.mycompany.tokobunga.model.Toko;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

public class ModelTest {

    public static void main(String[] args) {
        System.out.println("=== MENJALANKAN UNIT & INTEGRATION TEST TOKOBUNGA ===");

        ujiPembuatanProdukValid();
        ujiValidasiPelangganTidakValid();
        ujiDuplikasiIdPelanggan();
        ujiDaftarProdukReadOnly();
        ujiIntegrasiFileIo();
    }

    private static void ujiPembuatanProdukValid() {
        try {
            BuketBunga buket = new BuketBunga("Buket Mawar", 50000, "Mawar Merah", 10);
            assert "Buket Mawar".equals(buket.getNama()) : "Nama produk tidak sesuai";
            assert buket.hitungHarga() >= 50000 : "Harga produk tidak valid";
            System.out.println("[PASS] TC-01: Pembuatan objek BuketBunga valid.");
        } catch (AssertionError | IllegalArgumentException e) {
            System.out.println("[FAIL] TC-01: " + e.getMessage());
        }
    }

    private static void ujiValidasiPelangganTidakValid() {
        try {
            new DataPelanggan("A", "123");
            System.out.println("[FAIL] TC-02: Seharusnya melempar IllegalArgumentException.");
        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] TC-02: Validasi DataPelanggan menolak input tidak valid.");
        }
    }

    private static void ujiDuplikasiIdPelanggan() {
        try {
            Toko tokoUji = new Toko("Toko Uji");
            tokoUji.tambahPelanggan("PLG001", new DataPelanggan("Alya", "081234567801"));
            tokoUji.tambahPelanggan("PLG001", new DataPelanggan("Budi", "081234567802"));
            System.out.println("[FAIL] TC-03: Seharusnya menolak duplikasi ID pelanggan.");
        } catch (DataTokoException e) {
            System.out.println("[PASS] TC-03: Duplikasi ID pelanggan ditolak di Model.");
        } catch (IllegalArgumentException e) {
            System.out.println("[FAIL] TC-03: " + e.getMessage());
        }
    }

    private static void ujiDaftarProdukReadOnly() {
        try {
            Toko tokoUji = new Toko("Toko Enkapsulasi");
            tokoUji.tambahProduk(new BuketBunga("Buket Tulip", 70000, "Tulip Kuning", 6));
            List<Produk> daftarReadOnly = tokoUji.getDaftarProduk();
            daftarReadOnly.clear();
            System.out.println("[FAIL] TC-04: Seharusnya melempar UnsupportedOperationException.");
        } catch (UnsupportedOperationException e) {
            System.out.println("[PASS] TC-04: Enkapsulasi getDaftarProduk() read-only terjaga.");
        } catch (DataTokoException | IllegalArgumentException e) {
            System.out.println("[FAIL] TC-04: " + e.getMessage());
        }
    }

    private static void ujiIntegrasiFileIo() {
        Path fileAsli = Path.of(Toko.FILE_DATA);
        Path fileBackup = null;
        boolean adaFileAsli = Files.exists(fileAsli);

        try {
            if (adaFileAsli) {
                fileBackup = Files.createTempFile("tokobunga_backup_", ".dat");
                Files.copy(fileAsli, fileBackup, StandardCopyOption.REPLACE_EXISTING);
            }

            Toko tokoSimpan = new Toko("Toko Uji I/O");
            tokoSimpan.tambahProduk(new BuketBunga("Buket Anggrek", 85000, "Anggrek Putih", 5));
            tokoSimpan.tambahPelanggan("PLG009", new DataPelanggan("Nadia", "081234567809"));
            tokoSimpan.simpanDataKeFile();

            Toko tokoMuat = new Toko("Toko Uji I/O");
            tokoMuat.muatDataDariFile();
            assert tokoMuat.getJumlahProduk() == 1 : "Jumlah produk setelah muat tidak sesuai";
            assert tokoMuat.getJumlahPelanggan() == 1 : "Jumlah pelanggan setelah muat tidak sesuai";
            assert tokoMuat.isIdPelangganTerdaftar("PLG009") : "ID pelanggan PLG009 seharusnya termuat";

            System.out.println("[PASS] TC-05: Integrasi persistensi File I/O berhasil.");
        } catch (AssertionError | IOException | ClassNotFoundException
                | DataTokoException | IllegalArgumentException e) {
            System.out.println("[FAIL] TC-05: " + e.getMessage());
        } finally {
            try {
                if (adaFileAsli && fileBackup != null && Files.exists(fileBackup)) {
                    Files.move(fileBackup, fileAsli, StandardCopyOption.REPLACE_EXISTING);
                } else {
                    new File(Toko.FILE_DATA).delete();
                }
                if (fileBackup != null) {
                    Files.deleteIfExists(fileBackup);
                }
            } catch (IOException ignored) {
                // Pembersihan berkas uji bersifat best-effort
            }
        }
    }
}