/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import config.koneksi;
import model.stok;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class stokDao {

    // INSERT STOK
    public boolean insert(stok s) {
        String sql = "INSERT INTO stok "
                + "(id_produk, jumlah_stok, tanggal_stok) "
                + "VALUES (?, ?, ?)";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, s.getId_produk());
            ps.setInt(2, s.getJumlahStok());
            ps.setDate(3, (Date) s.getTanggal());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Insert stok gagal: " + e.getMessage());
            return false;
        }
    }

    // GET ALL STOK
    public List<stok> getAll() {
        List<stok> list = new ArrayList<>();

        String sql = "SELECT * FROM stok ORDER BY id_stok ASC";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                stok s = new stok(
                        rs.getInt("id_stok"),
                        rs.getInt("id_produk"),
                        rs.getInt("jumlah_stok"),
                        rs.getDate("tanggal_stok")
                );

                list.add(s);
            }

        } catch (SQLException e) {
            System.out.println("Get all stok gagal: " + e.getMessage());
        }

        return list;
    }

    // GET DATA UNTUK JTABLE
    public List<Object[]> getDataTabel() {
        List<Object[]> list = new ArrayList<>();

        String sql = "SELECT s.id_stok, p.nama_produk, "
                + "s.jumlah_stok, s.tanggal_stok "
                + "FROM stok s "
                + "JOIN produk p ON s.id_produk = p.id_produk "
                + "ORDER BY s.id_stok ASC";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Object[] data = {
                    rs.getInt("id_stok"),
                    rs.getString("nama_produk"),
                    rs.getInt("jumlah_stok"),
                    rs.getDate("tanggal_stok")
                };

                list.add(data);
            }

        } catch (SQLException e) {
            System.out.println("Get data tabel stok gagal: " + e.getMessage());
        }

        return list;
    }

    // UPDATE STOK
    public boolean update(stok s) {
        String sql = "UPDATE stok SET "
                + "id_produk = ?, jumlah_stok = ?, tanggal_stok = ? "
                + "WHERE id_stok = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, s.getId_produk());
            ps.setInt(2, s.getJumlahStok());
            ps.setDate(3, (Date) s.getTanggal());
            ps.setInt(4, s.getId_stok());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Update stok gagal: " + e.getMessage());
            return false;
        }
    }

    // DELETE STOK
    public boolean delete(int id_stok) {
        String sql = "DELETE FROM stok WHERE id_stok = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id_stok);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Delete stok gagal: " + e.getMessage());
            return false;
        }
    }

    // GET STOK BERDASARKAN ID
    public stok getById(int id_stok) {
        String sql = "SELECT * FROM stok WHERE id_stok = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id_stok);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new stok(
                            rs.getInt("id_stok"),
                            rs.getInt("id_produk"),
                            rs.getInt("jumlah_stok"),
                            rs.getDate("tanggal_stok")
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Get stok by ID gagal: " + e.getMessage());
        }

        return null;
    }

    // MENGHITUNG TOTAL STOK MASUK PER PRODUK
    public int getTotalStok(int id_produk) {
        String sql = "SELECT COALESCE(SUM(jumlah_stok), 0) "
                + "AS total FROM stok WHERE id_produk = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id_produk);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total");
                }
            }

        } catch (SQLException e) {
            System.out.println("Hitung total stok gagal: " + e.getMessage());
        }

        return 0;
    }
}