/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.tokobunga.model;

import com.mycompany.tokobunga.model.Toko;
import com.mycompany.tokobunga.model.DataTokoException;
import com.mycompany.tokobunga.model.DapatDikirim;
import com.mycompany.tokobunga.model.DapatCustom;
import com.mycompany.tokobunga.model.DataPelanggan;
import com.mycompany.tokobunga.model.Produk;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
/**
 *
 * @author Lenovo
 */
public class TransaksiPenjualan {
    private String catatLog(DataPelanggan pelanggan, Produk produk, int jumlah, int total) {
        FileWriter pipaTulis = null;
        try {
            pipaTulis = new FileWriter(Toko.FILE_LOG, true);
            String waktu = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            String log = String.format("[%s] Pelanggan: %s | Produk: %s | Jumlah: %d | Total: Rp%,d%n",
                    waktu, pelanggan.getNama(), produk.getNama(), jumlah, total);
            pipaTulis.write(log);
            System.out.println("-> [SYSTEM LOG] Transaksi dicatat ke file '" + Toko.FILE_LOG + "'.");
            return null; // null = log berhasil ditulis
        } catch (IOException e) {
            System.out.println("Peringatan: Gagal menulis log transaksi ke file. " + e.getMessage());
            return e.getMessage();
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

    
    public String prosesPesanGUI(DataPelanggan pelanggan, Produk produk, int jumlah) throws DataTokoException {
        if (pelanggan == null || produk == null) {
            throw new DataTokoException("Data pelanggan dan produk tidak boleh kosong.");
        }
        if (jumlah <= 0) {
            throw new DataTokoException("Jumlah pesanan harus lebih dari 0.");
        }
        if (!produk.isTersedia()) {
            throw new DataTokoException("Produk '" + produk.getNama() + "' sedang tidak tersedia.");
        }

        int total = produk.hitungHarga() * jumlah;
        StringBuilder struk = new StringBuilder();
        struk.append("Pelanggan : ").append(pelanggan.getNama())
             .append(" (").append(pelanggan.getNomorTelepon()).append(")\n");
        struk.append("Produk    : ").append(produk.getNama()).append("\n");
        struk.append("Jumlah    : ").append(jumlah).append("\n");
        struk.append(String.format("Total     : Rp%,d%n", total));
        struk.append("Status    : Pesanan diterima dan sedang diproses.\n");

        if (produk instanceof DapatDikirim) {
            struk.append("Catatan   : Produk ini dapat dikirim ke alamat pelanggan.");
        } else {
            struk.append("Catatan   : Produk ini tidak memiliki layanan pengiriman.");
        }
        if (produk instanceof DapatCustom) {
            struk.append("\nCustom    : Produk ini dapat dikustom sesuai permintaan.");
        }

        String galatLog = catatLog(pelanggan, produk, jumlah, total);
        if (galatLog != null) {
            struk.append("\n\n[Peringatan] Gagal menulis log_transaksi.txt: ").append(galatLog);
        }
        return struk.toString();
    }
}

    

