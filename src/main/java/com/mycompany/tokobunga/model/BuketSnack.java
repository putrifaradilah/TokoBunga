/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.tokobunga.model;

import com.mycompany.tokobunga.model.Produk;

/**
 *
 * @author Lenovo
 */
public class BuketSnack extends Produk implements DapatDikirim {
    private static final long serialVersionUID = -6798532020228854428L;
    
    private int jumlahSnack;
    private String ukuran;

    public BuketSnack(String nama, int harga, int jumlahSnack, String ukuran) {
        super(nama, harga);
        this.jumlahSnack = jumlahSnack;
        this.ukuran = ukuran;
    }

    @Override
    public int hitungHarga() {
        int tambahan = ukuran.equalsIgnoreCase("Besar") ? 20000 : 10000;
        return getHarga() + (jumlahSnack * 3000) + tambahan;
    }

    @Override
    public void tampilkanInfo() {
        System.out.println("Jenis produk: Buket Snack");
        System.out.println("Nama produk: " + getNama());
        System.out.println("Ukuran: " + ukuran);
        System.out.println("Jumlah snack: " + jumlahSnack);
        System.out.printf("Total harga  : Rp%,d%n", hitungHarga());
    }
    
    @Override
    public void prosesPesanan() {
        System.out.println("Pesanan buket snack sedang disusun dan dibungkus.");
    }

    @Override
    public void prosesPengiriman() {
        System.out.println("Buket snack dapat dikirim ke alamat pelanggan.");
    }
    @Override
    public String getInfoTeks() {
        return String.format("[Buket Snack] %s | Snack: %d | Ukuran: %s | Harga: Rp%,d",
                getNama(), this.jumlahSnack, this.ukuran, hitungHarga());
    }
}