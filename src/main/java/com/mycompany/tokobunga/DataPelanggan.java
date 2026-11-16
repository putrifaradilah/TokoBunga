/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.tokobunga;

import java.io.Serializable;

/**
 *
 * @author Lenovo
 */
public class DataPelanggan implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String nama;
    private String nomorTelepon;

    public DataPelanggan(String nama, String nomorTelepon) {
        this.nama = nama;
        this.nomorTelepon = nomorTelepon;
    }

    public String getNama() { return nama; }
    public String getNomorTelepon() { return nomorTelepon; }

    public void tampilkanInfo() {
        System.out.println("Nama pelanggan  : " + nama);
        System.out.println("Nomor telepon   : " + nomorTelepon);
    }
    
}
