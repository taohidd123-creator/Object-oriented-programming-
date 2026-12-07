/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author HYPE AMD
 */
public class petugas {
    private String id_petugas;
    private String namaPetugas;
    private String usernamePetugas;
    private String passwordPetugas;

    public petugas(String id_petugas, String namaPetugas, String usernamePetugas, String passwordPetugas) {
        this.id_petugas = id_petugas;
        this.namaPetugas = namaPetugas;
        this.usernamePetugas = usernamePetugas;
        this.passwordPetugas = passwordPetugas;
    }

    public petugas() {
    }
    

    public String getId_petugas() {
        return id_petugas;
    }

    public void setId_petugas(String id_petugas) {
        this.id_petugas = id_petugas;
    }

    public String getNamaPetugas() {
        return namaPetugas;
    }

    public void setNamaPetugas(String namaPetugas) {
        this.namaPetugas = namaPetugas;
    }

    public String getUsernamePetugas() {
        return usernamePetugas;
    }

    public void setUsernamePetugas(String usernamePetugas) {
        this.usernamePetugas = usernamePetugas;
    }

    public String getPasswordPetugas() {
        return passwordPetugas;
    }

    public void setPasswordPetugas(String passwordPetugas) {
        this.passwordPetugas = passwordPetugas;
    }
    
    
}
