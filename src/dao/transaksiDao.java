/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package dao;

import config.koneksi;
import model.transaksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class transaksiDao {

    // Mengambil semua data transaksi
    public List<transaksi> getAll() {
        List<transaksi> list = new ArrayList<>();

        String sql = "SELECT * FROM transaksi";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String tgl = rs.getString("tanggal");

                transaksi t = new transaksi(
                    rs.getInt("id_transaksi"),
                    rs.getString("id_anggota"),
                    rs.getString("id_petugas"),
                    tgl != null ? java.sql.Date.valueOf(tgl.substring(0, 10)) : null,
                    rs.getBigDecimal("total")
                );

                list.add(t);
            }

        } catch (SQLException e) {
            System.out.println("Gagal mengambil data transaksi: "
                    + e.getMessage());
        }

        return list;
    }

    // Mengambil transaksi berdasarkan ID
    public transaksi getById(int id) {
        String sql = "SELECT * FROM transaksi WHERE id_transaksi = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String tgl = rs.getString("tanggal");

                    return new transaksi(
                        rs.getInt("id_transaksi"),
                        rs.getString("id_anggota"),
                        rs.getString("id_petugas"),
                        tgl != null ? java.sql.Date.valueOf(tgl.substring(0, 10)) : null,
                        rs.getBigDecimal("total")
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Gagal mencari transaksi: "
                    + e.getMessage());
        }

        return null;
    }

    // Mengambil transaksi berdasarkan anggota
    public List<transaksi> getByAnggota(String idAnggota) {
        List<transaksi> list = new ArrayList<>();

        String sql = "SELECT * FROM transaksi WHERE id_anggota = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, idAnggota);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String tgl = rs.getString("tanggal");

                    transaksi t = new transaksi(
                        rs.getInt("id_transaksi"),
                        rs.getString("id_anggota"),
                        rs.getString("id_petugas"),
                        tgl != null ? java.sql.Date.valueOf(tgl.substring(0, 10)) : null,
                        rs.getBigDecimal("total")
                    );

                    list.add(t);
                }
            }

        } catch (SQLException e) {
            System.out.println("Gagal mencari transaksi anggota: "
                    + e.getMessage());
        }

        return list;
    }

    // Menambahkan transaksi
    public boolean insert(transaksi t) {
        String sql = "INSERT INTO transaksi "
                   + "(id_anggota, id_petugas, tanggal, total) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, t.getId_anggota());
            ps.setString(2, t.getId_petugas());
            ps.setString(3, new java.sql.Date(t.getTanggal().getTime()).toString());
            ps.setBigDecimal(4, t.getTotal());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Gagal menambahkan transaksi: "
                    + e.getMessage());
            return false;
        }
    }

    // Mengubah transaksi
    public boolean update(transaksi t) {
        String sql = "UPDATE transaksi SET "
                   + "id_anggota = ?, id_petugas = ?, tanggal = ?, total = ? "
                   + "WHERE id_transaksi = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, t.getId_anggota());
            ps.setString(2, t.getId_petugas());
            ps.setString(3, new java.sql.Date(t.getTanggal().getTime()).toString());
            ps.setBigDecimal(4, t.getTotal());
            ps.setInt(5, t.getId_transaksi());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Gagal mengubah transaksi: "
                    + e.getMessage());
            return false;
        }
    }

    // Menghapus transaksi
    public boolean delete(int id) {
        String sql = "DELETE FROM transaksi WHERE id_transaksi = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Gagal menghapus transaksi: "
                    + e.getMessage());
            return false;
        }
    }
}
