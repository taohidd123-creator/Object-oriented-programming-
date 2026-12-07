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
import java.util.Date;
public class transaksi {
    private int id_transaksi;
    private String id_anggota;
 
    private Date tanggal;
    private BigDecimal total;

    public transaksi() {
    }

    public transaksi(int id_transaksi, String id_anggota, Date tanggal, BigDecimal total) {
        this.id_transaksi = id_transaksi;
        this.id_anggota = id_anggota;
   
        this.tanggal = tanggal;
        this.total = total;
    }

    public int getId_transaksi() {
        return id_transaksi;
    }

    public void setId_transaksi(int id_transaksi) {
        this.id_transaksi = id_transaksi;
    }

    public String getId_anggota() {
        return id_anggota;
    }

    public void setId_anggota(String id_anggota) {
        this.id_anggota = id_anggota;
    }

    public Date getTanggal() {
        return tanggal;
    }

    public void setTanggal(Date tanggal) {
        this.tanggal = tanggal;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }
}

    

    
    
   