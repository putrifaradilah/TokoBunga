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
public class BuketBunga extends Produk implements DapatDikirim, DapatCustom {
    private static final long serialVersionUID = 4642688434166581647L;

    private String jenisBunga;
    private int jumlahBunga;

    public BuketBunga(String nama, int harga, String jenisBunga, int jumlahBunga) {
        super(nama, harga);
        this.jenisBunga = jenisBunga;
        this.jumlahBunga = jumlahBunga;
    }

    @Override
    public int hitungHarga() {
        return getHarga() + (jumlahBunga * 5000);
    }

    @Override
    public void tampilkanInfo() {
        System.out.println("Jenis produk: Buket Bunga");
        System.out.println("Nama produk: " + getNama());
        System.out.println("Jenis bunga: " + jenisBunga);
        System.out.println("Jumlah bunga: " + jumlahBunga);
        System.out.printf("Total harga  : Rp%,d%n", hitungHarga());
    }
    @Override
    public void prosesPesanan() {
        System.out.println("Pesanan buket bunga sedang dirangkai dan disiapkan.");
    }

    @Override
    public void prosesPengiriman() {
        System.out.println("Buket bunga dapat dikirim ke alamat pelanggan.");
    }

    @Override
    public void prosesCustom() {
        System.out.println("Buket bunga dapat dikustom sesuai jenis dan jumlah bunga yang diinginkan.");
    }
    
    @Override
    public String getInfoTeks() {
        return String.format("[Buket Bunga] %s | Bunga: %s | Jumlah: %d | Harga: Rp%,d",
                getNama(), this.jenisBunga, this.jumlahBunga, hitungHarga());
    }
}
