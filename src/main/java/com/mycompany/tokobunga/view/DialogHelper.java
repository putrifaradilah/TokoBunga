package com.mycompany.tokobunga.view;

import java.util.List;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.Region;

/**
 * Utilitas reusable untuk seluruh variasi Alert dan Dialog.
 * Dipakai bersama oleh kode Java murni (Tokobunga.java) maupun Controller FXML.
 * Semua method bersifat static sehingga tidak perlu membuat objek DialogHelper.
 */
public class DialogHelper {

    // 1. Alert umum (INFORMATION, WARNING, ERROR) dengan header
    public static void tampilkanAlert(AlertType tipe, String judul, String header, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(header);
        alert.setContentText(pesan);
        // Agar teks panjang / banyak baris (misal struk) tidak terpotong di beberapa OS
        alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        alert.showAndWait();
    }

    // Overloading ringkas tanpa header
    public static void tampilkanAlert(AlertType tipe, String judul, String pesan) {
        tampilkanAlert(tipe, judul, null, pesan);
    }

    // 2. Alert CONFIRMATION menggunakan Optional<ButtonType>
    //    true  -> pengguna menekan OK
    //    false -> pengguna menekan Cancel atau menutup jendela lewat tombol X
    public static boolean tampilkanKonfirmasi(String judul, String header, String pesan) {
        Alert konfirmasi = new Alert(AlertType.CONFIRMATION);
        konfirmasi.setTitle(judul);
        konfirmasi.setHeaderText(header);
        konfirmasi.setContentText(pesan);
        konfirmasi.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);

        Optional<ButtonType> hasil = konfirmasi.showAndWait();
        return hasil.isPresent() && hasil.get() == ButtonType.OK;
    }

    // 3. TextInputDialog menggunakan Optional<String>
    public static Optional<String> tampilkanInputTeks(String judul, String header,
                                                      String prompt, String nilaiDefault) {
        TextInputDialog dialog = new TextInputDialog(nilaiDefault);
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(prompt);
        return dialog.showAndWait();
    }

    // 4. ChoiceDialog<T> menggunakan Optional<T>
    public static <T> Optional<T> tampilkanPilihan(String judul, String header,
                                                   String prompt, T nilaiDefault, List<T> opsi) {
        ChoiceDialog<T> dialog = new ChoiceDialog<>(nilaiDefault, opsi);
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(prompt);
        return dialog.showAndWait();
    }
}
