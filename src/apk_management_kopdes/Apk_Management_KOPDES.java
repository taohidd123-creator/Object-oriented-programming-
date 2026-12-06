package apk_management_kopdes;

import config.koneksi;
<<<<<<< HEAD
import model.transaksi;
import model.petugas;
import model.anggota;
import dao.transaksiDao;
import dao.anggotaDao;
import dao.*;
import java.util.Date;
import model.anggota;
import View.loginView;
public class Apk_Management_KOPDES {

    public static void main(String[] args){
     loginView log = new loginView();
     log.setVisible(true);
=======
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
>>>>>>> 7b61d6af282c6113a9331d273132479cb3c6d130
      
    }
}

