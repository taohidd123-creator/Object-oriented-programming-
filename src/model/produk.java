/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author Hypernova
 */
import java.math.BigDecimal;

public class produk {
    private int id_produk;
    private int id_kategori;
    private String namaProduk;
    private BigDecimal hargaProduk;

    public produk(int id_produk, String namaProduk, int id_kategori, BigDecimal hargaProduk) {
        this.id_produk = id_produk;
        this.namaProduk = namaProduk;
        this.id_kategori = id_kategori;
        this.hargaProduk = hargaProduk;
       
    }

    public produk() {
    }
    
    @Override
    public String toString(){
        return namaProduk;
    }

    
    public int getId_produk() {
        return id_produk;
    }

    public void setId_produk(int id_produk) {
        this.id_produk = id_produk;
    }

    public int getId_kategori() {
        return id_kategori;
    }

    public void setId_kategori(int id_kategori) {
        this.id_kategori = id_kategori;
    }


    public String getNamaProduk() {
        return namaProduk;
    }

    public void setNamaProduk(String namaProduk) {
        this.namaProduk = namaProduk;
    }

    public BigDecimal getHargaProduk() {
        return hargaProduk;
    }

    public void setHargaProduk(BigDecimal hargaProduk) {
        this.hargaProduk = hargaProduk;
    }
    
    
}
