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
import dao.kategoriDao;
import java.sql.Connection;
import dao.produkDao;
import java.math.BigDecimal;
import java.util.Date;
import model.kategori;
import model.produk;
import model.stok;


public class Apk_Management_KOPDES {

    public static void main(String[] args) {
        stok s1 = new stok(1, 1, 11, "2");
        kategoriDao daoK = new kategoriDao();
        daoK.delete(2);
        produk p = new produk(1, "usu", 1, new BigDecimal("10.000"));
        produkDao dao = new produkDao();
        dao.insert(p);
      
    }
}