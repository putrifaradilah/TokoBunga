package com.mycompany.tokobunga.model;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Scanner;


public class Toko {

    public static final String FILE_DATA = "data_toko.dat";
    public static final String FILE_LOG = "log_transaksi.txt";
    public static final int PANJANG_MINIMAL_NAMA_TOKO = 3;

    private String namaToko;
    private RuangRangkai ruangRangkai;
    private ArrayList<Produk> daftarProduk;
    private HashMap<String, DataPelanggan> daftarPelanggan;

    public Toko(String namaToko) {
        setNamaToko(namaToko);
        this.ruangRangkai = new RuangRangkai("Ruang Rangkai Utama", 3, "08.00 - 17.00 WIB");
        this.daftarProduk = new ArrayList<>();
        this.daftarPelanggan = new HashMap<>();
    }

    public String getNamaToko() {
        return namaToko;
    }

    public void setNamaToko(String namaToko) {
        if (namaToko == null || namaToko.trim().length() < PANJANG_MINIMAL_NAMA_TOKO) {
            throw new IllegalArgumentException(
                    "Nama toko minimal " + PANJANG_MINIMAL_NAMA_TOKO + " karakter.");
        }
        this.namaToko = namaToko.trim();
    }

    public RuangRangkai getRuangRangkai() {
        return ruangRangkai;
    }

    public void tambahProduk(Produk produk) throws DataTokoException {
        if (produk == null) {
            throw new IllegalArgumentException("Objek produk tidak boleh null.");
        }
        if (isNamaProdukTerdaftar(produk.getNama())) {
            throw new DataTokoException(
                    "Produk dengan nama '" + produk.getNama() + "' sudah terdaftar.");
        }
        daftarProduk.add(produk);
    }

    public Produk cariProduk(String nama) throws DataTokoException {
        if (nama == null || nama.isBlank()) {
            throw new DataTokoException("Nama pencarian produk tidak boleh kosong.");
        }
        for (Produk produk : daftarProduk) {
            if (produk.getNama().equalsIgnoreCase(nama.trim())) {
                return produk;
            }
        }
        throw new DataTokoException("Produk dengan nama '" + nama.trim() + "' tidak ditemukan.");
    }

    public List<Produk> cariProdukBerdasarkanHarga(int hargaMaks) throws DataTokoException {
        List<Produk> hasil = new ArrayList<>();
        for (Produk produk : daftarProduk) {
            if (produk.hitungHarga() <= hargaMaks) {
                hasil.add(produk);
            }
        }
        if (hasil.isEmpty()) {
            throw new DataTokoException("Tidak ada produk sesuai batas harga tersebut.");
        }
        return Collections.unmodifiableList(hasil);
    }

    public Produk getProduk(int nomor) throws DataTokoException {
        if (nomor < 1 || nomor > daftarProduk.size()) {
            throw new DataTokoException("Nomor produk tidak tersedia.");
        }
        return daftarProduk.get(nomor - 1);
    }

    public int getJumlahProduk() {
        return daftarProduk.size();
    }

    public List<Produk> getDaftarProduk() {
        return Collections.unmodifiableList(this.daftarProduk);
    }

    public boolean isNamaProdukTerdaftar(String nama) {
        if (nama == null) {
            return false;
        }
        for (Produk p : daftarProduk) {
            if (p.getNama().equalsIgnoreCase(nama.trim())) {
                return true;
            }
        }
        return false;
    }

    public void hapusProduk(int index) throws DataTokoException {
        if (index < 0 || index >= daftarProduk.size()) {
            throw new DataTokoException("Indeks produk tidak valid.");
        }
        daftarProduk.remove(index);
    }

    public int getJumlahProdukTersedia() {
        int total = 0;
        for (Produk p : daftarProduk) {
            if (p.isTersedia()) {
                total++;
            }
        }
        return total;
    }

    public void tambahPelanggan(String id, DataPelanggan pelanggan) throws DataTokoException {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID pelanggan tidak boleh kosong.");
        }
        if (pelanggan == null) {
            throw new IllegalArgumentException("Data pelanggan tidak boleh null.");
        }
        String key = id.trim();
        if (daftarPelanggan.containsKey(key)) {
            throw new DataTokoException("ID pelanggan sudah digunakan.");
        }
        daftarPelanggan.put(key, pelanggan);
    }

    public DataPelanggan cariPelanggan(String id) throws DataTokoException {
        if (id == null || id.isBlank()) {
            throw new DataTokoException("ID pelanggan tidak boleh kosong.");
        }
        DataPelanggan pelanggan = daftarPelanggan.get(id.trim());
        if (pelanggan == null) {
            throw new DataPelangganNotFoundException(id.trim());
        }
        return pelanggan;
    }

    public int getJumlahPelanggan() {
        return daftarPelanggan.size();
    }

    public boolean isIdPelangganTerdaftar(String id) {
        if (id == null) {
            return false;
        }
        return daftarPelanggan.containsKey(id.trim());
    }

    public List<String> getDaftarIdPelanggan() {
        List<String> ids = new ArrayList<>(daftarPelanggan.keySet());
        Collections.sort(ids);
        return Collections.unmodifiableList(ids);
    }

    public void simpanDataKeFile() throws IOException {
        try (ObjectOutputStream mesinPembeku =
                new ObjectOutputStream(new FileOutputStream(FILE_DATA))) {
            mesinPembeku.writeObject(this.daftarProduk);
            mesinPembeku.writeObject(this.daftarPelanggan);
        }
    }

    @SuppressWarnings("unchecked")
    public void muatDataDariFile() throws IOException, ClassNotFoundException {
        File cekFile = new File(FILE_DATA);
        if (!cekFile.exists()) {
            return;
        }
        try (ObjectInputStream mesinPembangkit =
                new ObjectInputStream(new FileInputStream(cekFile))) {
            this.daftarProduk = (ArrayList<Produk>) mesinPembangkit.readObject();
            this.daftarPelanggan = (HashMap<String, DataPelanggan>) mesinPembangkit.readObject();
        }
    }

    public String getSemuaProdukTeks() {
        if (daftarProduk.isEmpty()) {
            return "Belum ada produk yang tersimpan di toko.";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < daftarProduk.size(); i++) {
            sb.append(i + 1).append(". ")
              .append(daftarProduk.get(i).getInfoTeks())
              .append("\n");
        }
        return sb.toString();
    }

    public String cariProdukLiveTeks(String kataKunci) {
        if (kataKunci == null || kataKunci.trim().isEmpty()) {
            return getSemuaProdukTeks();
        }
        StringBuilder sb = new StringBuilder();
        int nomor = 1;
        for (Produk p : daftarProduk) {
            if (p.getNama().toLowerCase().contains(kataKunci.trim().toLowerCase())) {
                sb.append(nomor++).append(". ")
                  .append(p.getInfoTeks())
                  .append("\n");
            }
        }
        if (sb.length() == 0) {
            return "Tidak ada produk yang cocok dengan kata kunci: \"" + kataKunci + "\"";
        }
        return sb.toString();
    }

    public String bacaLogTransaksiTeks() {
        File fileLog = new File(FILE_LOG);
        if (!fileLog.exists()) {
            return "Belum ada catatan transaksi pada " + FILE_LOG + ".";
        }
        StringBuilder sb = new StringBuilder();
        try (Scanner mesinBaca = new Scanner(fileLog)) {
            while (mesinBaca.hasNextLine()) {
                sb.append(mesinBaca.nextLine()).append("\n");
            }
        } catch (FileNotFoundException e) {
            return "Gagal membaca file log: " + e.getMessage();
        }
        return sb.length() == 0 ? "File log masih kosong." : sb.toString();
    }

    private static class DataPelangganNotFoundException extends DataTokoException {
        DataPelangganNotFoundException(String id) {
            super("Pelanggan dengan ID " + id + " tidak ditemukan.");
        }
    }
}