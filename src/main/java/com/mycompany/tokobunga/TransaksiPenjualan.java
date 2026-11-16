/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.tokobunga;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
/**
 *
 * @author Lenovo
 */
public class TransaksiPenjualan {
    private void catatLog(DataPelanggan pelanggan, Produk produk, int jumlah, int total) {
        FileWriter pipaTulis = null;
        try {
            pipaTulis = new FileWriter(Toko.FILE_LOG, true);
            String waktu = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            String log = String.format("[%s] Pelanggan: %s | Produk: %s | Jumlah: %d | Total: Rp%,d%n",
                    waktu, pelanggan.getNama(), produk.getNama(), jumlah, total);
            pipaTulis.write(log);
            System.out.println("-> [SYSTEM LOG] Transaksi dicatat ke file '" + Toko.FILE_LOG + "'.");
        } catch (IOException e) {
            System.out.println("Peringatan: Gagal menulis log transaksi ke file. " + e.getMessage());
        } finally {
            try {
                if (pipaTulis != null) pipaTulis.close();
            } catch (IOException e) {
                System.out.println("Peringatan: Gagal menutup file log. " + e.getMessage());
            }
        }
    }
    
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
        
        catatLog(pelanggan, produk, jumlah, total);
    }
}

    

