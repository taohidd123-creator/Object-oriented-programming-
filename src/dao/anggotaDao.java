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
import model.anggota;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class anggotaDao {
    public List<anggota> getAll() {

        List<anggota> data = new ArrayList<>();

        String sql = "SELECT * FROM anggota";

        try (Connection con = koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                anggota a = new anggota(
                    rs.getString("id_anggota"),
                    rs.getString("nama_anggota"),
                    rs.getString("alamat"),
                    rs.getString("no_telp")
                );

                data.add(a);
            }

        } catch (SQLException e) {
            System.out.println("Gagal mengambil data anggota: " + e.getMessage());
        }

        return data;
    }

    public boolean insert(anggota a) {

        String sql = "INSERT INTO anggota "
                   + "(id_anggota, nama_anggota, alamat, no_telp) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection con = koneksi.getConnection();
     PreparedStatement ps = con.prepareStatement(sql))  {

            ps.setString(1, a.getId_anggota());
            ps.setString(2, a.getNamaAnggota());
            ps.setString(3, a.getAlamatAnggota());
            ps.setString(4, a.getNoTelp());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Gagal menambahkan anggota: " + e.getMessage());
            return false;
        }
    }

    // MENGUBAH DATA ANGGOTA
    public boolean update(anggota a) {

        String sql = "UPDATE anggota SET "
                   + "nama_anggota = ?, alamat = ?, no_telp = ? "
                   + "WHERE id_anggota = ?";

        try (Connection con = koneksi.getConnection();
     PreparedStatement ps = con.prepareStatement(sql))  {

            ps.setString(1, a.getNamaAnggota());
            ps.setString(2, a.getAlamatAnggota());
            ps.setString(3, a.getNoTelp());
            ps.setString(4, a.getId_anggota());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Gagal mengubah anggota: " + e.getMessage());
            return false;
        }
    }

    // MENGHAPUS ANGGOTA
    public boolean delete(String idAnggota) {

        String sql = "DELETE FROM anggota WHERE id_anggota = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, idAnggota);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Gagal menghapus anggota: " + e.getMessage());
            return false;
        }
    }

    // MENCARI ANGGOTA BERDASARKAN ID
    public anggota getById(String idAnggota) {

        String sql = "SELECT * FROM anggota WHERE id_anggota = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, idAnggota);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return new anggota(
                        rs.getString("id_anggota"),
                        rs.getString("nama_anggota"),
                        rs.getString("alamat"),
                        rs.getString("no_telp")
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Gagal mencari anggota: " + e.getMessage());
        }

        return null;
    }

    // Jumlah anggota (untuk dashboard)
    public int count() {
        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM anggota");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            System.out.println("Gagal menghitung anggota: " + e.getMessage());
            return 0;
        }
    }
}
