/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.tokobunga;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

/**
 *
 * @author Lenovo
 */
public class Toko {
    public static final String FILE_DATA = "data_toko.dat";
    public static final String FILE_LOG = "log_transaksi.txt";

    private String namaToko;
    private RuangRangkai ruangRangkai;
    private ArrayList<Produk> daftarProduk;
    private HashMap<String, DataPelanggan> daftarPelanggan;

    public Toko(String namaToko) {
        this.namaToko = namaToko;
        this.ruangRangkai = new RuangRangkai("Ruang Rangkai Utama", 3, "08.00 - 17.00 WIB");
        this.daftarProduk = new ArrayList<>();
        this.daftarPelanggan = new HashMap<>();
    }

    public String getNamaToko() { return namaToko; }
    public RuangRangkai getRuangRangkai() { return ruangRangkai; }

    public void tampilkanInfoKomponen() {
        System.out.println("\n=== INFO KOMPONEN TOKO (COMPOSITION) ===");
        System.out.println("Nama toko        : " + namaToko);
        System.out.println("Komponen internal yang dibuat otomatis oleh Toko:");
        ruangRangkai.tampilkanInfo();
        System.out.println("Catatan: jika objek Toko dihapus, RuangRangkai ikut hilang.");
    }
    
    public void tambahProduk(Produk produk) {
        daftarProduk.add(produk);
    }

    public Produk cariProduk(String nama) throws DataTokoException {
        for (Produk produk : daftarProduk) {
            if (produk.getNama().equalsIgnoreCase(nama.trim())) return produk;
        }
        throw new DataTokoException("Produk dengan nama '" + nama + "' tidak ditemukan.");
    }

    public ArrayList<Produk> cariProdukBerdasarkanHarga(int hargaMaks) throws DataTokoException {
        ArrayList<Produk> hasil = new ArrayList<>();
        for (Produk produk : daftarProduk) {
            if (produk.hitungHarga() <= hargaMaks) hasil.add(produk);
        }
        if (hasil.isEmpty()) throw new DataTokoException("Tidak ada produk sesuai batas harga tersebut.");
        return hasil;
    }
    
    public Produk getProduk(int nomor) throws DataTokoException {
        if (nomor < 1 || nomor > daftarProduk.size()) {
            throw new DataTokoException("Nomor produk tidak tersedia.");
        }
        return daftarProduk.get(nomor - 1);
    }

    public int getJumlahProduk() { return daftarProduk.size(); }

    public void lihatSemuaProduk() {
        System.out.println("\n=== DATA PRODUK (AGGREGATION - ArrayList) ===");
        if (daftarProduk.isEmpty()) {
            System.out.println("Belum ada produk.");
            return;
        }
        for (int i = 0; i < daftarProduk.size(); i++) {
            System.out.println("\nData ke-" + (i + 1));
            daftarProduk.get(i).tampilkanInfo();
        }
        System.out.println("\nTotal produk: " + daftarProduk.size());
    }

    public void lihatDaftarSingkatProduk() {
        System.out.println("\n=== DAFTAR PRODUK ===");
        for (int i = 0; i < daftarProduk.size(); i++) {
            System.out.println((i + 1) + ". " + daftarProduk.get(i).getNama());
        }
    }
    
    public void tambahPelanggan(String id, DataPelanggan pelanggan) throws DataTokoException {
        if (daftarPelanggan.containsKey(id)) {
            throw new DataTokoException("ID pelanggan sudah digunakan.");
        }
        daftarPelanggan.put(id, pelanggan);
    }

    public DataPelanggan cariPelanggan(String id) throws DataTokoException {
        DataPelanggan pelanggan = daftarPelanggan.get(id);
        if (pelanggan == null) {
            throw new DataTokoException("Pelanggan dengan ID " + id + " tidak ditemukan.");
        }
        return pelanggan;
    }

    public int getJumlahPelanggan() { return daftarPelanggan.size(); }

    public void lihatSemuaPelanggan() {
        System.out.println("\n=== DATA PELANGGAN (AGGREGATION - HashMap) ===");
        if (daftarPelanggan.isEmpty()) {
            System.out.println("Belum ada data pelanggan.");
            return;
        }
        for (Map.Entry<String, DataPelanggan> data : daftarPelanggan.entrySet()) {
            System.out.println("\nID pelanggan : " + data.getKey());
            data.getValue().tampilkanInfo();
        }
        System.out.println("\nTotal pelanggan: " + daftarPelanggan.size());
    }
    
    public void simpanDataKeFile() {
        try {
            FileOutputStream fileKeluar = new FileOutputStream(FILE_DATA);
            ObjectOutputStream mesinPembeku = new ObjectOutputStream(fileKeluar);
            
            mesinPembeku.writeObject(this.daftarProduk);
            mesinPembeku.writeObject(this.daftarPelanggan);

            mesinPembeku.close();
            System.out.println("-> [SYSTEM LOG] Data berhasil disimpan (Serialization) ke file '" + FILE_DATA + "'.");
            System.out.println("   Produk tersimpan   : " + daftarProduk.size());
            System.out.println("   Pelanggan tersimpan: " + daftarPelanggan.size());
        } catch (IOException e) {
            System.out.println("-> [SYSTEM ERROR] Gagal menyimpan data: " + e.getMessage());
        }
    }
    
    @SuppressWarnings("unchecked")
    public boolean muatDataDariFile() {
        File cekFile = new File(FILE_DATA);
        if (!cekFile.exists()) {
            System.out.println("-> [SYSTEM LOG] File '" + FILE_DATA + "' belum ada, tidak ada data yang dimuat.");
            return false;
        }
        try {
            FileInputStream fileMasuk = new FileInputStream(cekFile);
            ObjectInputStream mesinPembangkit = new ObjectInputStream(fileMasuk);

            this.daftarProduk = (ArrayList<Produk>) mesinPembangkit.readObject();
            this.daftarPelanggan = (HashMap<String, DataPelanggan>) mesinPembangkit.readObject();

            mesinPembangkit.close();
            System.out.println("-> [SYSTEM LOG] Data berhasil dimuat (Deserialization) dari file '" + FILE_DATA + "'.");
            System.out.println("   Produk dimuat   : " + daftarProduk.size());
            System.out.println("   Pelanggan dimuat: " + daftarPelanggan.size());
            return true;
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("-> [SYSTEM ERROR] Gagal memuat data: " + e.getMessage());
            return false;
        }
    }
    
    public void bacaLogTransaksi() {
        System.out.println("\n=== RIWAYAT LOG TRANSAKSI (" + FILE_LOG + ") ===");
        try {
            File fileLog = new File(FILE_LOG);
            if (!fileLog.exists()) {
                System.out.println("Belum ada log transaksi toko.");
                return;
            }
           
            Scanner mesinBaca = new Scanner(fileLog);
            int jumlahBaris = 0;
            while (mesinBaca.hasNextLine()) {
                System.out.println(mesinBaca.nextLine());
                jumlahBaris++;
            }
            mesinBaca.close();
            System.out.println("-> [SYSTEM LOG] Selesai membaca log. Jumlah catatan: " + jumlahBaris);
        } catch (java.io.FileNotFoundException e) {
            System.out.println("-> [SYSTEM ERROR] Gagal membuka file log: " + e.getMessage());
        }
    }
    
    public String getSemuaProdukTeks() {
        if (daftarProduk.isEmpty()) {
            return "Belum ada produk yang tersimpan di toko.";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < daftarProduk.size(); i++) {
            sb.append(i + 1).append(". ")
              .append(daftarProduk.get(i).getInfoTeks())
              .append("\n");
        }
        return sb.toString();
    }

    public String cariProdukLiveTeks(String kataKunci) {
        if (kataKunci == null || kataKunci.trim().isEmpty()) {
            return getSemuaProdukTeks();
        }
        StringBuilder sb = new StringBuilder();
        int nomor = 1;
        for (Produk p : daftarProduk) {
            if (p.getNama().toLowerCase().contains(kataKunci.trim().toLowerCase())) {
                sb.append(nomor++).append(". ")
                  .append(p.getInfoTeks())
                  .append("\n");
            }
        }
        if (sb.length() == 0) {
            return "Tidak ada produk yang cocok dengan kata kunci: \"" + kataKunci + "\"";
        }
        return sb.toString();
    }
    
    public ArrayList<Produk> getDaftarProduk() {
        return daftarProduk;
    }

    public void hapusProduk(int index) throws DataTokoException {
        if (index < 0 || index >= daftarProduk.size()) {
            throw new DataTokoException("Indeks produk tidak valid.");
        }
        daftarProduk.remove(index);
    }

    public boolean isPelangganTerdaftar(String id) {
        if (id == null) return false;
        return daftarPelanggan.containsKey(id.trim().toUpperCase());
    }

    public ArrayList<DataPelanggan> getDaftarPelanggan() {
        return new ArrayList<>(daftarPelanggan.values());
    }
        
}
        
