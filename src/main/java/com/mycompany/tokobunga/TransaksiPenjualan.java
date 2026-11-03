/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.tokobunga;

/**
 *
 * @author Lenovo
 */
public class TransaksiPenjualan {
    public void prosesPesan(DataPelanggan pelanggan, Produk produk, int jumlah) throws DataTokoException {
        if (pelanggan == null || produk == null) {
            throw new DataTokoException("Data pelanggan dan produk tidak boleh kosong.");
        }
        if (jumlah <= 0) {
            throw new DataTokoException("Jumlah pesanan harus lebih dari 0.");
        }

        int total = produk.hitungHarga() * jumlah;

        System.out.println("\n=== TRANSAKSI PENJUALAN (ASSOCIATION) ===");
        System.out.println("Pelanggan        : " + pelanggan.getNama() + " (" + pelanggan.getNomorTelepon() + ")");
        System.out.println("Produk           : " + produk.getNama());
        System.out.println("Jumlah pesanan   : " + jumlah);
        System.out.printf("Total bayar      : Rp%,d%n", total);

        System.out.println("\nProses pesanan:");
        produk.prosesPesanan();

        if (produk instanceof DapatDikirim) {
            ((DapatDikirim) produk).prosesPengiriman();
        } else {
            System.out.println("Produk ini tidak memiliki layanan pengiriman.");
        }

        System.out.println("\nStatus transaksi : BERHASIL, pesanan " + pelanggan.getNama()
                + " sedang diproses.");
    }
}

    

