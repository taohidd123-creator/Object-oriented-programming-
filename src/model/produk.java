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
    private String id_supplier;
    
    private String namaKategori;
    private int stok;
    private String namaSupplier;

    public produk() {
    }

    public produk(int id_produk, String namaProduk, int id_kategori, BigDecimal hargaProduk,String id_supplier) {
        this.id_produk = id_produk;
        this.namaProduk = namaProduk;
        this.id_kategori = id_kategori;
        this.hargaProduk = hargaProduk;
        this.id_supplier = id_supplier;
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
    
    public String getSupplier() {
        return id_supplier;
    }

    public void setSupplier(String id_supplier) {
        this.id_supplier = id_supplier;
    }

    public String getNamaKategori() {
        return namaKategori;
    }

    public void setNamaKategori(String namaKategori) {
        this.namaKategori = namaKategori;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        this.stok = stok;
    }

    public String getNamaSupplier() {
         return namaSupplier;
    }

    public void setNamaSupplier(String namaSupplier) {
        this.namaSupplier = namaSupplier;
    }
    
    
    
  
    
}
