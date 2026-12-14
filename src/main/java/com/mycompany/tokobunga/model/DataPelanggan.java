/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.tokobunga.model;

import java.io.Serializable;

public class DataPelanggan implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final int PANJANG_MINIMAL_NAMA = 2;
    private static final String POLA_TELEPON = "\\d{8,15}";

    private String nama;
    private String nomorTelepon;

    public DataPelanggan(String nama, String nomorTelepon) {
        if (nama == null || nama.trim().length() < PANJANG_MINIMAL_NAMA) {
            throw new IllegalArgumentException(
                    "Nama pelanggan minimal terdiri dari " + PANJANG_MINIMAL_NAMA + " karakter.");
        }
        String telpBersih = (nomorTelepon == null) ? "" : nomorTelepon.trim();
        if (!telpBersih.matches(POLA_TELEPON)) {
            throw new IllegalArgumentException(
                    "Nomor telepon harus terdiri dari 8 hingga 15 digit angka.");
        }
        this.nama = nama.trim();
        this.nomorTelepon = telpBersih;
    }

    public String getNama() {
        return nama;
    }

  
    public String getNomorTelepon() {
        return nomorTelepon;
    }

    public void tampilkanInfo() {
        System.out.println("Nama pelanggan : " + nama);
        System.out.println("Nomor telepon  : " + nomorTelepon);
    }
}
