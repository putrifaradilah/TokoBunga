/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.tokobunga;
import java.util.Scanner;
import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.HashMap;
import java.util.Map;
/**
 *
 * @author Lenovo
 */
public class Tokobunga {
    private static final Toko tokoBunga = new Toko("Toko Bunga Melati");
    private static final TransaksiPenjualan transaksi = new TransaksiPenjualan(); 
    private static final Scanner input = new Scanner(System.in);

    public static void isiDataAwal() {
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
                tokoBunga.tambahProduk(new BuketBunga(nama, harga, bunga, jumlahBunga));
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
                tokoBunga.tambahProduk(new BuketSnack(nama, harga, jumlahSnack, ukuranSnack));
                break;

            case 3:
                System.out.print("Ukuran papan (Kecil/Sedang/Besar): ");
                String ukuranPapan = input.nextLine();
                validasiTeks(ukuranPapan, "Ukuran papan");
                System.out.print("Ucapan: ");
                String ucapan = input.nextLine();
                validasiTeks(ucapan, "Ucapan");
                tokoBunga.tambahProduk(new BungaPapan(nama, harga, ukuranPapan, ucapan));
                break;

            default:
                throw new DataTokoException("Jenis produk tidak tersedia.");
        }
        System.out.println("Produk berhasil ditambahkan.");
    }

    public static void cariProdukMenu() throws DataTokoException {
        System.out.println("\n=== CARI PRODUK ===");
        System.out.print("Masukkan nama produk: ");
        String nama = input.nextLine();
        validasiTeks(nama, "Nama produk");
        Produk produk = tokoBunga.cariProduk(nama);
        produk.tampilkanInfo();
    }

    public static void cariBerdasarkanHarga() throws DataTokoException {
        int hargaMaks = bacaAngka("Masukkan harga maksimal: ");
        if (hargaMaks <= 0) throw new DataTokoException("Harga maksimal harus lebih dari 0.");
        ArrayList<Produk> hasil = (ArrayList<Produk>) tokoBunga.cariProdukBerdasarkanHarga(hargaMaks);
        for (Produk produk : hasil) {
            produk.tampilkanInfo();
            System.out.println();
        }
    }

    public static void simulasiProses() throws DataTokoException {
        if (tokoBunga.getJumlahProduk() == 0) throw new DataTokoException("Belum ada produk untuk disimulasikan.");
        tokoBunga.lihatDaftarSingkatProduk();
        int nomor = bacaAngka("Pilih nomor produk: ");
        Produk produk = tokoBunga.getProduk(nomor);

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

    public static void tambahPelanggan() throws DataTokoException {
        System.out.println("\n=== TAMBAH PELANGGAN ===");
        System.out.print("ID pelanggan: ");
        String id = input.nextLine().trim();
        validasiTeks(id, "ID pelanggan");

        System.out.print("Nama pelanggan: ");
        String nama = input.nextLine();
        validasiTeks(nama, "Nama pelanggan");
        System.out.print("Nomor telepon: ");
        String telepon = input.nextLine();
        validasiTeks(telepon, "Nomor telepon");

        tokoBunga.tambahPelanggan(id, new DataPelanggan(nama, telepon));
        System.out.println("Data pelanggan berhasil ditambahkan.");
    }

    public static void cariPelanggan() throws DataTokoException {
        System.out.print("Masukkan ID pelanggan: ");
        String id = input.nextLine().trim();
        validasiTeks(id, "ID pelanggan");
        DataPelanggan pelanggan = tokoBunga.cariPelanggan(id);
        System.out.println("\nData pelanggan ditemukan:");
        System.out.println("ID pelanggan : " + id);
        pelanggan.tampilkanInfo();
    }
    
    public static void prosesTransaksi() throws DataTokoException {
        if (tokoBunga.getJumlahProduk() == 0) throw new DataTokoException("Belum ada produk untuk ditransaksikan.");
        if (tokoBunga.getJumlahPelanggan() == 0) throw new DataTokoException("Belum ada pelanggan untuk ditransaksikan.");

        tokoBunga.lihatSemuaPelanggan();
        System.out.print("\nMasukkan ID pelanggan: ");
        String id = input.nextLine().trim();
        validasiTeks(id, "ID pelanggan");
        DataPelanggan pelanggan = tokoBunga.cariPelanggan(id);

        tokoBunga.lihatDaftarSingkatProduk();
        int nomor = bacaAngka("Pilih nomor produk: ");
        Produk produk = tokoBunga.getProduk(nomor);

        int jumlah = bacaAngka("Jumlah pesanan: ");
        transaksi.prosesPesan(pelanggan, produk, jumlah);
    }

    private static void tampilkanMenu() {
        System.out.println("\n========================================");
        System.out.println("   SISTEM PENGELOLAAN " + tokoBunga.getNamaToko().toUpperCase());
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
        System.out.println("10.Info Komponen Toko (Composition)");
        System.out.println("11. Proses Transaksi Penjualan (Association)");
        System.out.println("12. Simpan Data ke File (Serialization)");
        System.out.println("13. Muat Data dari File (Deserialization)");
        System.out.println("14. Baca Log Transaksi (File I/O Teks)");
        System.out.println("15. Simpan & Keluar");
        System.out.println("========================================");
    }

    public static void main(String[] args) {
        if (!tokoBunga.muatDataDariFile()) {
            System.out.println("-> [SYSTEM LOG] Memakai data awal bawaan program.");
            isiDataAwal();
        }
        tokoBunga.tampilkanInfoKomponen();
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
                        tokoBunga.lihatSemuaProduk();
                        break;
                    case 3:
                        cariProdukMenu();
                        break;
                    case 4:
                        cariBerdasarkanHarga();
                        break;
                    case 5:
                        System.out.println("Total produk: " + tokoBunga.getJumlahProduk());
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
                        tokoBunga.lihatSemuaPelanggan();
                        break;
                    case 10:
                        tokoBunga.tampilkanInfoKomponen();
                        break;
                    case 11:
                        prosesTransaksi();
                        break;
                    case 12:
                        tokoBunga.simpanDataKeFile();
                        break;
                    case 13:
                        tokoBunga.muatDataDariFile();
                        break;
                    case 14:
                        tokoBunga.bacaLogTransaksi();
                        break;
                    case 15:
                        System.out.println("Menyimpan data sebelum keluar...");
                        tokoBunga.simpanDataKeFile();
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
        } while (pilih != 15);
        input.close();
    }
}