/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package apk_management_kopdes;

/**
 *
 * @author HYPE AMD
 */

import config.koneksi;
import java.sql.Connection;

public class Apk_Management_KOPDES {

    public static void main(String[] args) {

        try (Connection conn = koneksi.getConnection()) {

            System.out.println("Koneksi database berhasil!");

            // Nanti jalankan aplikasi di sini
            // new LoginView().setVisible(true);

        } catch (Exception e) {

            System.out.println("Koneksi database gagal!");
            e.printStackTrace();

        }
    }
}