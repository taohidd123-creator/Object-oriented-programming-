/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import config.koneksi;
import model.produk;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class produkDao {

    // Mengambil semua data produk
    public List<produk> getAll() {
        List<produk> list = new ArrayList<>();

        String sql = "SELECT * FROM produk";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                produk p = new produk(
                    rs.getInt("id_produk"),
                    rs.getInt("id_kategori"),
                    rs.getString("id_supplier"),
                    rs.getString("nama_produk"),
                    rs.getBigDecimal("harga")
                );

                list.add(p);
            }

        } catch (SQLException e) {
            System.out.println("Gagal mengambil produk: "
                    + e.getMessage());
        }

        return list;
    }

    // Mengambil produk berdasarkan ID
    public produk getById(int id) {
        String sql = "SELECT * FROM produk WHERE id_produk = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new produk(
                        rs.getInt("id_produk"),
                        rs.getInt("id_kategori"),
                        rs.getString("id_supplier"),
                        rs.getString("nama_produk"),
                        rs.getBigDecimal("harga")
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Gagal mencari produk: "
                    + e.getMessage());
        }

        return null;
    }

    // Menambahkan produk
    public boolean insert(produk p) {
        String sql = "INSERT INTO produk "
                   + "(id_kategori, id_supplier, nama_produk, harga) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, p.getId_kategori());
            ps.setString(2, p.getId_supplier());
            ps.setString(3, p.getNamaProduk());
            ps.setBigDecimal(4, p.getHargaProduk());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Gagal menambahkan produk: "
                    + e.getMessage());
            return false;
        }
    }

    // Mengubah produk
    public boolean update(produk p) {
        String sql = "UPDATE produk SET "
                   + "id_kategori = ?, id_supplier = ?, "
                   + "nama_produk = ?, harga = ? "
                   + "WHERE id_produk = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, p.getId_kategori());
            ps.setString(2, p.getId_supplier());
            ps.setString(3, p.getNamaProduk());
            ps.setBigDecimal(4, p.getHargaProduk());
            ps.setInt(5, p.getId_produk());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Gagal mengubah produk: "
                    + e.getMessage());
            return false;
        }
    }

    // Menghapus produk
    public boolean delete(int id) {
        String sql = "DELETE FROM produk WHERE id_produk = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Gagal menghapus produk: "
                    + e.getMessage());
            return false;
        }
    }
}