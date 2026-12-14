/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.tokobunga.model;

import java.io.Serializable;
/**
 *
 * @author Lenovo
 */
public class RuangRangkai implements Serializable {
    private static final long serialVersionUID = 1L;

    private String namaRuang;
    private int jumlahPerangkai;
    private String jamOperasional;

    public RuangRangkai(String namaRuang, int jumlahPerangkai, String jamOperasional) {
        this.namaRuang = namaRuang;
        this.jumlahPerangkai = jumlahPerangkai;
        this.jamOperasional = jamOperasional;
    }

    public String getNamaRuang() { return namaRuang; }
    public int getJumlahPerangkai() { return jumlahPerangkai; }
    public String getJamOperasional() { return jamOperasional; }

    public void tampilkanInfo() {
        System.out.println("Nama ruang       : " + namaRuang);
        System.out.println("Jumlah perangkai : " + jumlahPerangkai + " orang");
        System.out.println("Jam operasional  : " + jamOperasional);
    }
    
}
