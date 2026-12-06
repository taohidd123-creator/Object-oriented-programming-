/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package dao;

import config.koneksi;
import model.detailTransaksi;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class detailtransaksiDao {

    // Mengambil semua data detail transaksi
    public List<detailTransaksi> getAll() {
        List<detailTransaksi> list = new ArrayList<>();

        String sql = "SELECT * FROM detailtransaksi";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                detailTransaksi d = new detailTransaksi();
                d.setId_detail(rs.getInt("id_detail"));
                d.setId_transaksi(rs.getInt("id_transaksi"));
                d.setId_produk(rs.getInt("id_produk"));
                d.setJumlah(rs.getInt("jumlah"));
                d.setHarga(rs.getBigDecimal("harga"));
                d.setSubtotal(rs.getBigDecimal("subtotal"));

                list.add(d);
            }

        } catch (SQLException e) {
            System.out.println("Gagal mengambil data detail transaksi: "
                    + e.getMessage());
        }

        return list;
    }

    // Mengambil detail transaksi berdasarkan ID
    public detailTransaksi getById(int id) {
        String sql = "SELECT * FROM detailtransaksi WHERE id_detail = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    detailTransaksi d = new detailTransaksi();
                    d.setId_detail(rs.getInt("id_detail"));
                    d.setId_transaksi(rs.getInt("id_transaksi"));
                    d.setId_produk(rs.getInt("id_produk"));
                    d.setJumlah(rs.getInt("jumlah"));
                    d.setHarga(rs.getBigDecimal("harga"));
                    d.setSubtotal(rs.getBigDecimal("subtotal"));

                    return d;
                }
            }

        } catch (SQLException e) {
            System.out.println("Gagal mencari detail transaksi: "
                    + e.getMessage());
        }

        return null;
    }

    // Mengambil semua detail milik satu transaksi
    public List<detailTransaksi> getByTransaksi(int idTransaksi) {
        List<detailTransaksi> list = new ArrayList<>();

        String sql = "SELECT * FROM detailtransaksi WHERE id_transaksi = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idTransaksi);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    detailTransaksi d = new detailTransaksi(idTransaksi, idTransaksi, idTransaksi, idTransaksi, BigDecimal.ZERO, BigDecimal.ZERO);
                    d.setId_detail(rs.getInt("id_detail"));
                    d.setId_transaksi(rs.getInt("id_transaksi"));
                    d.setId_produk(rs.getInt("id_produk"));
                    d.setJumlah(rs.getInt("jumlah"));
                    d.setHarga(rs.getBigDecimal("harga"));
                    d.setSubtotal(rs.getBigDecimal("subtotal"));

                    list.add(d);
                }
            }

        } catch (SQLException e) {
            System.out.println("Gagal mencari detail transaksi: "
                    + e.getMessage());
        }

        return list;
    }

    // Menambahkan detail transaksi
    public boolean insert(detailTransaksi d) {
        String sql = "INSERT INTO detailtransaksi "
                   + "(id_transaksi, id_produk, jumlah, harga, subtotal) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            BigDecimal subtotal = d.getHarga()
                    .multiply(BigDecimal.valueOf(d.getJumlah()));

            ps.setInt(1, d.getId_transaksi());
            ps.setInt(2, d.getId_produk());
            ps.setInt(3, d.getJumlah());
            ps.setBigDecimal(4, d.getHarga());
            ps.setBigDecimal(5, subtotal);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Gagal menambahkan detail transaksi: "
                    + e.getMessage());
            return false;
        }
    }

    // Mengubah detail transaksi
    public boolean update(detailTransaksi d) {
        String sql = "UPDATE detailtransaksi SET "
                   + "id_transaksi = ?, id_produk = ?, jumlah = ?, "
                   + "harga = ?, subtotal = ? "
                   + "WHERE id_detail = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            BigDecimal subtotal = d.getHarga()
                    .multiply(BigDecimal.valueOf(d.getJumlah()));

            ps.setInt(1, d.getId_transaksi());
            ps.setInt(2, d.getId_produk());
            ps.setInt(3, d.getJumlah());
            ps.setBigDecimal(4, d.getHarga());
            ps.setBigDecimal(5, subtotal);
            ps.setInt(6, d.getId_detail());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Gagal mengubah detail transaksi: "
                    + e.getMessage());
            return false;
        }
    }

    // Menghapus detail transaksi
    public boolean delete(int id) {
        String sql = "DELETE FROM detailtransaksi WHERE id_detail = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Gagal menghapus detail transaksi: "
                    + e.getMessage());
            return false;
        }
    }
}
