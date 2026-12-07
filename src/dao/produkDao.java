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

    // INSERT PRODUK
    public boolean insert(produk p) {

        String sql = "INSERT INTO produk "
                   + "(nama_produk, id_kategori, harga) "
                   + "VALUES (?, ?, ?)";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, p.getNamaProduk());
            pst.setInt(2, p.getId_kategori());
            pst.setBigDecimal(3, p.getHargaProduk());

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Insert produk gagal: " + e.getMessage());
            return false;
        }
    }


    public List<produk> getAll() {

        List<produk> daftarProduk = new ArrayList<>();

        String sql = "SELECT * FROM produk ORDER BY id_produk ASC";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {

                produk p = new produk();

                p.setId_produk(rs.getInt("id_produk"));
                p.setNamaProduk(rs.getString("nama_produk"));
                p.setId_kategori(rs.getInt("id_kategori"));
                p.setHargaProduk(new BigDecimal(
                        rs.getString("harga")));

                daftarProduk.add(p);
            }

        } catch (SQLException e) {
            System.out.println("Menampilkan produk gagal: " + e.getMessage());
        }

        return daftarProduk;
    }

    // MENAMPILKAN PRODUK BESERTA KATEGORI DAN TOTAL STOK
    public List<Object[]> getDataTabel() {

        List<Object[]> data = new ArrayList<>();

        String sql = "SELECT "
                   + "p.id_produk, "
                   + "p.nama_produk, "
                   + "k.nama_kategori, "
                   + "p.harga, "
                   + "COALESCE(SUM(s.jumlah_stok), 0) AS stok "
                   + "FROM produk p "
                   + "JOIN kategori k "
                   + "ON p.id_kategori = k.id_kategori "
                   + "LEFT JOIN stok s "
                   + "ON p.id_produk = s.id_produk "
                   + "GROUP BY p.id_produk "
                   + "ORDER BY p.id_produk ASC";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {

                Object[] baris = {
                    rs.getInt("id_produk"),
                    rs.getString("nama_produk"),
                    rs.getString("nama_kategori"),
                    rs.getBigDecimal("harga"),
                    rs.getInt("stok")
                };

                data.add(baris);
            }

        } catch (SQLException e) {
            System.out.println("Menampilkan tabel produk gagal: "
                    + e.getMessage());
        }

        return data;
    }

    // UPDATE PRODUK
    public boolean update(produk p) {

        String sql = "UPDATE produk SET "
                   + "nama_produk = ?, "
                   + "id_kategori = ?, "
                   + "harga = ? "
                   + "WHERE id_produk = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, p.getNamaProduk());
            pst.setInt(2, p.getId_kategori());
            pst.setBigDecimal(3, p.getHargaProduk());
            pst.setInt(4, p.getId_produk());

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Update produk gagal: " + e.getMessage());
            return false;
        }
    }

    // DELETE PRODUK
    public boolean delete(int id_produk) {

        String sql = "DELETE FROM produk WHERE id_produk = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, id_produk);

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Delete produk gagal: " + e.getMessage());
            return false;
        }
    }

    // MENCARI PRODUK BERDASARKAN ID
    public produk getById(int id_produk) {

        String sql = "SELECT * FROM produk WHERE id_produk = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, id_produk);

            try (ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {

                    produk p = new produk();

                    p.setId_produk(rs.getInt("id_produk"));
                    p.setNamaProduk(rs.getString("nama_produk"));
                    p.setId_kategori(rs.getInt("id_kategori"));

                    p.setHargaProduk(new BigDecimal(
                            rs.getString("harga")));

                    return p;
                }
            }

        } catch (SQLException e) {
            System.out.println("Mencari produk gagal: " + e.getMessage());
        }

        return null;
    }

    public int getJumlahProduk() {
    int jumlah = 0;

    String sql = "SELECT COUNT(*) FROM produk";

    try {
        PreparedStatement ps = koneksi.getConnection().prepareStatement(sql);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            jumlah = rs.getInt(1);
        }

    } catch (Exception e) {
        System.out.println(e.getMessage());
    }

    return jumlah;
}
}

