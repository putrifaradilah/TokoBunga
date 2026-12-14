/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.tokobunga.model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 *
 * @author Lenovo
 */
public abstract class Produk implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String nama;
    private int harga;

    private String kategori;
    private LocalDate tanggalMasuk;
    private String catatan;
    private boolean habis;

    public Produk(String nama, int harga) {
        this.nama = nama;
        this.harga = harga;
    }

    public String getNama() { return nama; }
    public int getHarga() { return harga; }

    public int hitungHarga() { return harga; }

    public void tampilkanInfo() {
        System.out.println("Nama produk: " + nama);
        System.out.println("Harga dasar: Rp" + harga);
    }
    public abstract void prosesPesanan();
    
    public String getInfoTeks() {
        return String.format("Nama: %s | Harga: Rp%,d", this.nama, hitungHarga());
    }

    public String getKategori() { return (kategori == null || kategori.isBlank()) ? "Umum" : kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }

    public LocalDate getTanggalMasuk() { return tanggalMasuk; }
    public void setTanggalMasuk(LocalDate tanggalMasuk) { this.tanggalMasuk = tanggalMasuk; }

    public String getCatatan() { return (catatan == null || catatan.isBlank()) ? "-" : catatan; }
    public void setCatatan(String catatan) { this.catatan = catatan; }

    public boolean isTersedia() { return !habis; }
    public void setTersedia(boolean tersedia) { this.habis = !tersedia; }

    public String getDetailLengkap() {
        String tgl = (tanggalMasuk != null) ? tanggalMasuk.toString() : "-";
        String status = isTersedia() ? "Tersedia untuk dipesan" : "Stok habis / tidak tersedia";
        return getInfoTeks()
                + "\n\nKategori     : " + getKategori()
                + "\nTanggal Masuk: " + tgl
                + "\nStatus       : " + status
                + "\nCatatan      : " + getCatatan();
    }
}

