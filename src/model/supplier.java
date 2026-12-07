/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author Hypernova
 */
public class supplier {
    private String id_supplier;
    private String namaSupplier;
    private String alamat;
    private String noTelp;

    public supplier() {
    }

    public supplier(String id_supplier, String namaSupplier, String alamat, String noTelp) {
        this.id_supplier = id_supplier;
        this.namaSupplier = namaSupplier;
        this.alamat = alamat;
        this.noTelp = noTelp;
    }
    
   

    public String getId_supplier() {
        return id_supplier;
    }

    public void setId_supplier(String id_supllier) {
        this.id_supplier = id_supllier;
    }

    public String getNamaSupplier() {
        return namaSupplier;
    }

    public void setNamaSupplier(String namaSupllier) {
        this.namaSupplier = namaSupllier;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public String getNoTelp() {
        return noTelp;
    }

    public void setNoTelp(String noTelp) {
        this.noTelp = noTelp;
    }
    
    
}
