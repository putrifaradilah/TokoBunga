/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.tokobunga;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 *
 * @author Lenovo
 */
public class Toko {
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
}
