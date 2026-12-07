/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package dao;

import config.koneksi;
import config.tanggalUtil;
import model.detailTransaksi;
import model.transaksi;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class transaksiDao {

    public List<transaksi> getAllTransaksi() {
        List<transaksi> list = new ArrayList<>();

        String sql = "SELECT * FROM transaksi ORDER BY tanggal DESC, id_transaksi DESC";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new transaksi(
                    rs.getInt("id_transaksi"),
                    rs.getString("id_anggota"),
                    tanggalUtil.fromSql(rs.getString("tanggal")),
                    rs.getBigDecimal("total")
                ));
            }

        } catch (SQLException e) {
            System.out.println("Gagal mengambil data transaksi: " + e.getMessage());
        }

        return list;
    }

    // ID transaksi berikutnya (dipakai bila kolom ID dikosongkan)
    public int nextId() {
        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COALESCE(MAX(id_transaksi), 0) + 1 FROM transaksi");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 1;
        } catch (SQLException e) {
            System.out.println("Gagal membuat ID transaksi: " + e.getMessage());
            return 1;
        }
    }

    public boolean exists(int idTransaksi) {
        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM transaksi WHERE id_transaksi = ?")) {
            ps.setInt(1, idTransaksi);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.out.println("Gagal memeriksa transaksi: " + e.getMessage());
            return false;
        }
    }

    // Menyimpan transaksi + semua detailnya dalam SATU transaksi database:
    // kalau salah satu gagal, semuanya dibatalkan (rollback).
    public boolean insertTransaksi(transaksi t, List<detailTransaksi> details) {
        String sqlHeader = "INSERT INTO transaksi (id_transaksi, id_anggota, tanggal, total) "
                         + "VALUES (?, ?, ?, ?)";
        String sqlDetail = "INSERT INTO detailtransaksi "
                         + "(id_transaksi, id_produk, jumlah, harga, subtotal) "
                         + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = koneksi.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sqlHeader)) {
                    ps.setInt(1, t.getId_transaksi());
                    ps.setString(2, t.getId_anggota());
                    ps.setString(3, tanggalUtil.toSql(t.getTanggal()));
                    ps.setBigDecimal(4, t.getTotal());
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(sqlDetail)) {
                    for (detailTransaksi d : details) {
                        BigDecimal subtotal = d.getHarga().multiply(BigDecimal.valueOf(d.getJumlah()));
                        ps.setInt(1, t.getId_transaksi());
                        ps.setInt(2, d.getId_produk());
                        ps.setInt(3, d.getJumlah());
                        ps.setBigDecimal(4, d.getHarga());
                        ps.setBigDecimal(5, subtotal);
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                conn.commit();
                return true;

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }

        } catch (SQLException e) {
            System.out.println("Gagal menyimpan transaksi: " + e.getMessage());
            return false;
        }
    }

    // Jumlah transaksi (untuk dashboard)
    public int count() {
        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM transaksi");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            System.out.println("Gagal menghitung transaksi: " + e.getMessage());
            return 0;
        }
    }
}
