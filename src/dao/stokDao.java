/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import config.koneksi;
import model.stok;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class stokDao {

    // Mengambil semua data stok
    public List<stok> getAll() {
        List<stok> list = new ArrayList<>();

        String sql = "SELECT * FROM stok";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                stok s = new stok(
                rs.getInt("id_stok"),
                    rs.getInt("id_produk"),
                    rs.getInt("jumlah_stok"),
                    rs.getDate("tanggal")
                );
                     
                String tgl = rs.getString("tanggal");
                if (tgl != null) {
                    s.setTanggal(java.sql.Date.valueOf(tgl.substring(0, 10)));
                }

                list.add(s);
            }

        } catch (SQLException e) {
            System.out.println("Gagal mengambil data stok: "
                    + e.getMessage());
        }

        return list;
    }

    // Mengambil stok berdasarkan ID
    public stok getById(int id) {
        String sql = "SELECT * FROM stok WHERE id_stok = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    stok s = new stok();
                    return new stok(
                    rs.getInt("id_stok"),
                        rs.getInt("id_produk"),
                        rs.getInt("jumlah_stok"),
                        rs.getDate("tanggal")
                    );
                    String tgl = rs.getString("tanggal");
                    if (tgl != null) {
                        s.setTanggal(java.sql.Date.valueOf(tgl.substring(0, 10)));
                    }

                    return s;
                }
            }

        } catch (SQLException e) {
            System.out.println("Gagal mencari stok: "
                    + e.getMessage());
        }

        return null;
    }

    // Mengambil stok berdasarkan produk
    public List<stok> getByProduk(int idProduk) {
        List<stok> list = new ArrayList<>();

        String sql = "SELECT * FROM stok WHERE id_produk = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idProduk);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    stok s = new stok();
                    s.setId_stok(rs.getInt("id_stok"));
                    s.setId_produk(rs.getInt("id_produk"));
                    s.setJumlahStok(rs.getInt("jumlah_stok"));

                    String tgl = rs.getString("tanggal");
                    if (tgl != null) {
                        s.setTanggal(java.sql.Date.valueOf(tgl.substring(0, 10)));
                    }

                    list.add(s);
                }
            }

        } catch (SQLException e) {
            System.out.println("Gagal mencari stok produk: "
                    + e.getMessage());
        }

        return list;
    }

    // Menambahkan stok
    public boolean insert(stok s) {
        String sql = "INSERT INTO stok "
                   + "(id_produk, jumlah_stok, tanggal) "
                   + "VALUES (?, ?, ?)";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, s.getId_produk());
            ps.setInt(2, s.getJumlahStok());
            ps.setString(3, new java.sql.Date(s.getTanggal().getTime()).toString());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Gagal menambahkan stok: "
                    + e.getMessage());
            return false;
        }
    }

    // Mengubah stok
    public boolean update(stok s) {
        String sql = "UPDATE stok SET "
                   + "id_produk = ?, jumlah_stok = ?, tanggal = ? "
                   + "WHERE id_stok = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, s.getId_produk());
            ps.setInt(2, s.getJumlahStok());
            ps.setString(3, new java.sql.Date(s.getTanggal().getTime()).toString());
            ps.setInt(4, s.getId_stok());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Gagal mengubah stok: "
                    + e.getMessage());
            return false;
        }
    }

    // Menghapus stok
    public boolean delete(int id) {
        String sql = "DELETE FROM stok WHERE id_stok = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Gagal menghapus stok: "
                    + e.getMessage());
            return false;
        }
    }
}