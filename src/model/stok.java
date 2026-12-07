/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author Hypernova
 */
import java.util.Date;
public class stok {
    private int id_stok;
    private int id_produk;
    private int jumlahStok;
    private Date tanggal;

    public stok() {
    }
    
    
    public stok(int id_stok, int id_produk, int jumlahStok, Date tanggal) {
        this.id_stok = id_stok;
        this.id_produk = id_produk;
        this.jumlahStok = jumlahStok;
        this.tanggal = tanggal;
    }

    public int getId_stok() {
        return id_stok;
    }

    public void setId_stok(int id_stok) {
        this.id_stok = id_stok;
    }

    public int getId_produk() {
        return id_produk;
    }

    public void setId_produk(int id_produk) {
        this.id_produk = id_produk;
    }

    public int getJumlahStok() {
        return jumlahStok;
    }

    public void setJumlahStok(int jumlahStok) {
        this.jumlahStok = jumlahStok;
    }

    public Date getTanggal() {
        return tanggal;
    }

    public void setTanggal(Date tanggal) {
        this.tanggal = tanggal;
    }
    
    
}
