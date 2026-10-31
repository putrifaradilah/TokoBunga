/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.tokobunga;
import java.util.Scanner;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.InputMismatchException;
import java.util.Map;
/**
 *
 * @author Lenovo
 */
public class Tokobunga {
    private static final ArrayList<Produk> dataProduk = new ArrayList<>();

    private static final HashMap<String, DataPelanggan> dataPelanggan = new HashMap<>();
    private static final Scanner input = new Scanner(System.in);

    public static void isiDataAwal() {
        dataProduk.add(new BuketBunga("Buket Mawar", 50000, "Mawar Merah", 10));
        dataProduk.add(new BuketSnack("Buket Cokelat", 40000, 8, "Besar"));
        dataProduk.add(new BungaPapan("Happy Wedding", 150000, "Sedang", "Selamat Menempuh Hidup Baru"));

        dataPelanggan.put("PLG001", new DataPelanggan("Alya", "081234567801"));
        dataPelanggan.put("PLG002", new DataPelanggan("Nadia", "081234567802"));
        dataPelanggan.put("PLG003", new DataPelanggan("Rizky", "081234567803"));
    }

    public static void validasiTeks(String teks, String namaField) throws DataTokoException {
        if (teks == null || teks.trim().isEmpty()) {
            throw new DataTokoException(namaField + " tidak boleh kosong.");
        }
    }

    public static int bacaAngka(String pesan) {
        System.out.print(pesan);
        String nilai = input.nextLine();
        try {
            return Integer.parseInt(nilai);
        } catch (NumberFormatException e) {
            throw new InputMismatchException("Input harus berupa angka.");
        }
    }

    public static void tambahProduk() throws DataTokoException {
        System.out.println("\n=== TAMBAH PRODUK ===");
        System.out.print("Nama produk: ");
        String nama = input.nextLine();
        validasiTeks(nama, "Nama produk");

        int harga = bacaAngka("Harga dasar: ");
        if (harga <= 0) throw new DataTokoException("Harga dasar harus lebih dari 0.");

        System.out.println("Jenis produk:");
        System.out.println("1. Buket Bunga");
        System.out.println("2. Buket Snack");
        System.out.println("3. Bunga Papan");
        int jenis = bacaAngka("Pilih jenis: ");

        switch (jenis) {
            case 1:
                System.out.print("Jenis bunga: ");
                String bunga = input.nextLine();
                validasiTeks(bunga, "Jenis bunga");
                int jumlahBunga = bacaAngka("Jumlah bunga: ");
                if (jumlahBunga <= 0) {
                    throw new DataTokoException("Jumlah bunga harus lebih dari 0.");
                }
                dataProduk.add(new BuketBunga(nama, harga, bunga, jumlahBunga));
                break;

            case 2:
                int jumlahSnack = bacaAngka("Jumlah snack: ");
                if (jumlahSnack <= 0) {
                    throw new DataTokoException("Jumlah snack harus lebih dari 0.");
                }
                System.out.print("Ukuran (Kecil/Besar): ");
                String ukuranSnack = input.nextLine();
                validasiTeks(ukuranSnack, "Ukuran");
                if (!ukuranSnack.equalsIgnoreCase("Kecil") && !ukuranSnack.equalsIgnoreCase("Besar")) {
                    throw new DataTokoException("Ukuran harus Kecil atau Besar.");
                }
                dataProduk.add(new BuketSnack(nama, harga, jumlahSnack, ukuranSnack));
                break;

            case 3:
                System.out.print("Ukuran papan (Kecil/Sedang/Besar): ");
                String ukuranPapan = input.nextLine();
                validasiTeks(ukuranPapan, "Ukuran papan");
                System.out.print("Ucapan: ");
                String ucapan = input.nextLine();
                validasiTeks(ucapan, "Ucapan");
                dataProduk.add(new BungaPapan(nama, harga, ukuranPapan, ucapan));
                break;

            default:
                throw new DataTokoException("Jenis produk tidak tersedia.");
        }
        System.out.println("Produk berhasil ditambahkan.");
    }

    public static void tampilkanProduk() {
        System.out.println("\n=== DATA PRODUK ===");
        if (dataProduk.isEmpty()) {
            System.out.println("Belum ada produk.");
            return;
        }
        for (int i = 0; i < dataProduk.size(); i++) {
            System.out.println("\nData ke-" + (i + 1));
            dataProduk.get(i).tampilkanInfo();
        }
        System.out.println("\nTotal produk: " + dataProduk.size());
    }

    public static Produk cariProduk(String nama) throws DataTokoException {
        validasiTeks(nama, "Nama produk");
        for (Produk produk : dataProduk) {
            if (produk.getNama().equalsIgnoreCase(nama.trim())) return produk;
        }
        throw new DataTokoException("Produk dengan nama '" + nama + "' tidak ditemukan.");
    }

    public static void cariProdukMenu() throws DataTokoException {
        System.out.println("\n=== CARI PRODUK ===");
        System.out.print("Masukkan nama produk: ");
        Produk produk = cariProduk(input.nextLine());
        produk.tampilkanInfo();
    }

    public static void cariBerdasarkanHarga() throws DataTokoException {
        int hargaMaks = bacaAngka("Masukkan harga maksimal: ");
        if (hargaMaks <= 0) throw new DataTokoException("Harga maksimal harus lebih dari 0.");
        boolean ditemukan = false;
        for (Produk produk : dataProduk) {
            if (produk.hitungHarga() <= hargaMaks) {
                produk.tampilkanInfo();
                System.out.println();
                ditemukan = true;
            }
        }
        if (!ditemukan) throw new DataTokoException("Tidak ada produk sesuai batas harga tersebut.");
    }

    public static void simulasiProses() throws DataTokoException {
        if (dataProduk.isEmpty()) throw new DataTokoException("Belum ada produk untuk disimulasikan.");
        tampilkanDaftarSingkat();
        int nomor = bacaAngka("Pilih nomor produk: ");
        if (nomor < 1 || nomor > dataProduk.size()) throw new DataTokoException("Nomor produk tidak tersedia.");
        Produk produk = dataProduk.get(nomor - 1);

        System.out.println("\n=== PROSES PESANAN ===");
        produk.tampilkanInfo();
        System.out.println("\nProses pesanan:");
        produk.prosesPesanan();

        System.out.println("\nPengecekan layanan:");
        if (produk instanceof DapatDikirim) ((DapatDikirim) produk).prosesPengiriman();
        else System.out.println("Produk ini tidak memiliki layanan pengiriman.");
        if (produk instanceof DapatCustom) ((DapatCustom) produk).prosesCustom();
        else System.out.println("Produk ini tidak memiliki layanan custom.");
    }

    private static void tampilkanDaftarSingkat() {
        System.out.println("\n=== DAFTAR PRODUK ===");
        for (int i = 0; i < dataProduk.size(); i++)
            System.out.println((i + 1) + ". " + dataProduk.get(i).getNama());
    }

    public static void tambahPelanggan() throws DataTokoException {
        System.out.println("\n=== TAMBAH PELANGGAN ===");
        System.out.print("ID pelanggan: ");
        String id = input.nextLine().trim();
        validasiTeks(id, "ID pelanggan");
        if (dataPelanggan.containsKey(id)) throw new DataTokoException("ID pelanggan sudah digunakan.");

        System.out.print("Nama pelanggan: ");
        String nama = input.nextLine();
        validasiTeks(nama, "Nama pelanggan");
        System.out.print("Nomor telepon: ");
        String telepon = input.nextLine();
        validasiTeks(telepon, "Nomor telepon");

        dataPelanggan.put(id, new DataPelanggan(nama, telepon));
        System.out.println("Data pelanggan berhasil ditambahkan.");
    }

    public static void cariPelanggan() throws DataTokoException {
        System.out.print("Masukkan ID pelanggan: ");
        String id = input.nextLine().trim();
        validasiTeks(id, "ID pelanggan");
        if (dataPelanggan.containsKey(id)) {
            System.out.println("\nData pelanggan ditemukan:");
            System.out.println("ID pelanggan : " + id);
            dataPelanggan.get(id).tampilkanInfo();
        } else {
            throw new DataTokoException("Pelanggan dengan ID " + id + " tidak ditemukan.");
        }
    }

    public static void tampilkanPelanggan() {
        System.out.println("\n=== DATA PELANGGAN ===");
        if (dataPelanggan.isEmpty()) {
            System.out.println("Belum ada data pelanggan.");
            return;
        }
        for (Map.Entry<String, DataPelanggan> data : dataPelanggan.entrySet()) {
            System.out.println("\nID pelanggan : " + data.getKey());
            data.getValue().tampilkanInfo();
        }
        System.out.println("\nTotal pelanggan: " + dataPelanggan.size());
    }

    private static void tampilkanMenu() {
        System.out.println("\n========================================");
        System.out.println("       SISTEM PENGELOLAAN TOKO BUNGA");
        System.out.println("========================================");
        System.out.println("1. Tambah Produk");
        System.out.println("2. Tampilkan Produk");
        System.out.println("3. Cari Produk Berdasarkan Nama");
        System.out.println("4. Cari Produk Berdasarkan Harga");
        System.out.println("5. Total Produk");
        System.out.println("6. Simulasi Proses Pesanan");
        System.out.println("7. Tambah Data Pelanggan (HashMap)");
        System.out.println("8. Cari Data Pelanggan (HashMap)");
        System.out.println("9. Tampilkan Semua Pelanggan (HashMap)");
        System.out.println("10. Keluar");
        System.out.println("========================================");
    }

    public static void main(String[] args) {
        isiDataAwal();
        int pilih = 0;
        do {
            try {
                tampilkanMenu();
                pilih = bacaAngka("Pilih menu: ");
                switch (pilih) {
                    case 1:
                        tambahProduk();
                        break;
                    case 2:
                        tampilkanProduk();
                        break;
                    case 3:
                        cariProdukMenu();
                        break;
                    case 4:
                        cariBerdasarkanHarga();
                        break;
                    case 5:
                        System.out.println("Total produk: " + dataProduk.size());
                        break;
                    case 6:
                        simulasiProses();
                        break;
                    case 7:
                        tambahPelanggan();
                        break;
                    case 8:
                        cariPelanggan();
                        break;
                    case 9:
                        tampilkanPelanggan();
                        break;
                    case 10:
                        System.out.println("Terima kasih telah menggunakan Sistem Pengelolaan Toko Bunga.");
                        break;
                    default:
                        System.out.println("Pilihan menu tidak tersedia.");
                        break;
                }
            } catch (InputMismatchException e) {
                System.out.println("[ERROR INPUT] " + e.getMessage());
            } catch (DataTokoException e) {
                System.out.println("[CUSTOM EXCEPTION] " + e.getMessage());
            } finally {
                System.out.println("[FINALLY] Proses menu telah selesai dijalankan.");
            }
        } while (pilih != 10);
        input.close();
    }
}