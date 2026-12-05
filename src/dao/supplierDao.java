/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import config.koneksi;
import model.supplier;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class supplierDao {

    
    public List<supplier> getAll() {
        List<supplier> list = new ArrayList<>();

        String sql = "SELECT * FROM supplier";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                supplier s = new supplier(
                    rs.getString("id_supplier"),
                    rs.getString("nama_supplier"),
                    rs.getString("alamat"),
                    rs.getString("no_telepon")
                );

                list.add(s);
            }

        } catch (SQLException e) {
            System.out.println("Gagal mengambil data supplier: "
                    + e.getMessage());
        }

        return list;
    }

    // Mengambil supplier berdasarkan ID
    public supplier getById(String id) {
        String sql = "SELECT * FROM supplier WHERE id_supplier = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new supplier(
                        rs.getString("id_supplier"),
                        rs.getString("nama_supplier"),
                        rs.getString("alamat"),
                        rs.getString("no_telepon")
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Gagal mencari supplier: "
                    + e.getMessage());
        }

        return null;
    }

    // Menambahkan supplier
    public boolean insert(supplier s) {
        String sql = "INSERT INTO supplier "
                   + "(id_supplier, nama_supplier, alamat, no_telepon) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, s.getId_supplier());
            ps.setString(2, s.getNamaSupplier());
            ps.setString(3, s.getAlamat());
            ps.setString(4, s.getNoTelp());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Gagal menambahkan supplier: "
                    + e.getMessage());
            return false;
        }
    }
    public boolean update(supplier s) {
        String sql = "UPDATE supplier SET "
                   + "nama_supplier = ?, alamat = ?, no_telepon = ? "
                   + "WHERE id_supplier = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, s.getNamaSupplier());
            ps.setString(2, s.getAlamat());
            ps.setString(3, s.getNoTelp());
            ps.setString(4, s.getId_supplier());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Gagal mengubah supplier: "
                    + e.getMessage());
            return false;
        }
    }

    // Menghapus supplier
    public boolean delete(String id) {
        String sql = "DELETE FROM supplier WHERE id_supplier = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, id);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Gagal menghapus supplier: "
                    + e.getMessage());
            return false;
        }
    }
}