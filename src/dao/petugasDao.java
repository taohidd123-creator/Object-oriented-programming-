/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

/**
 *
 * @author Hypernova
 */

import config.koneksi;
import model.petugas;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class petugasDao {

    public petugas login(String username, String password) {

        String sql = "SELECT * FROM petugas "
                   + "WHERE username = ? AND password = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new petugas(
                        rs.getString("id_petugas"),
                        rs.getString("nama_petugas"),
                        rs.getString("username"),
                        rs.getString("password")
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Login gagal: " + e.getMessage());
        }

        return null;
    }

    public List<petugas> getAll() {

        List<petugas> data = new ArrayList<>();

        String sql = "SELECT * FROM petugas";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                petugas p = new petugas(
                    rs.getString("id_petugas"),
                    rs.getString("nama_petugas"),
                    rs.getString("username"),
                    rs.getString("password")
                );

                data.add(p);
            }

        } catch (SQLException e) {
            System.out.println("Gagal mengambil data: " + e.getMessage());
        }

        return data;
    }

    // MENAMBAHKAN PETUGAS
    public boolean insert(petugas p) {

        String sql = "INSERT INTO petugas "
                   + "(id_petugas, nama_petugas, username, password) "
<<<<<<< HEAD
                   + "VALUES (?, ?, ?, ?, ?)";
=======
                   + "VALUES (?, ?, ?, ?)";
>>>>>>> d9eefb209fb0b9f5fe0815b33bac85bbad6d1134

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getId_petugas());
            ps.setString(2, p.getNamaPetugas());
            ps.setString(3, p.getUsernamePetugas());
            ps.setString(4, p.getPasswordPetugas());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Gagal menambahkan petugas: " + e.getMessage());
            return false;
        }
    }

    // MENGUBAH DATA PETUGAS
    public boolean update(petugas p) {

        String sql = "UPDATE petugas SET "
                   + "nama_petugas = ?, username = ?, "
                   + "password = ?"
                   + "WHERE id_petugas = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getNamaPetugas());
            ps.setString(2, p.getUsernamePetugas());
            ps.setString(3, p.getPasswordPetugas());
            ps.setString(4, p.getId_petugas());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Gagal mengubah petugas: " + e.getMessage());
            return false;
        }
    }

    // MENGHAPUS PETUGAS
    public boolean delete(String idPetugas) {

        String sql = "DELETE FROM petugas WHERE id_petugas = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, idPetugas);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Gagal menghapus petugas: " + e.getMessage());
            return false;
        }
    }

    public petugas getById(String idPetugas) {

        String sql = "SELECT * FROM petugas WHERE id_petugas = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, idPetugas);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new petugas(
                        rs.getString("id_petugas"),
                        rs.getString("nama_petugas"),
                        rs.getString("username"),
                        rs.getString("password")
                        
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Gagal mencari petugas: " + e.getMessage());
        }

        return null;
    }
}

