 /*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import config.koneksi;
import model.kategori;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class kategoriDao {

    public List<kategori> getAll() {
        List<kategori> list = new ArrayList<>();

        String sql = "SELECT * FROM kategori";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                kategori k = new kategori(
                    rs.getInt("id_kategori"),
                    rs.getString("nama_kategori")
                );

                list.add(k);
            }

        } catch (SQLException e) {
            System.out.println("Gagal mengambil data kategori: "
                    + e.getMessage());
        }

        return list;
    }

    public kategori getById(int id) {
        String sql = "SELECT * FROM kategori WHERE id_kategori = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new kategori(
                        rs.getInt("id_kategori"),
                        rs.getString("nama_kategori")
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Gagal mengambil kategori: "
                    + e.getMessage());
        }

        return null;
    }

   
    public boolean insert(kategori k) {
    String sql = "INSERT INTO kategori (nama_kategori) VALUES (?)";

    try (Connection conn = koneksi.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setString(1, k.getNamaKategori());

        int result = ps.executeUpdate();

        if (result > 0) {
            System.out.println("Kategori berhasil ditambahkan");
            return true;
        }

    } catch (SQLException e) {
        System.out.println("Gagal menambahkan kategori: "
                + e.getMessage());
    }

    return false;
}
    // Mengubah kategori
    public boolean update(kategori k) {
        String sql = "UPDATE kategori SET nama_kategori = ? "
                   + "WHERE id_kategori = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, k.getNamaKategori());
            ps.setInt(2, k.getId_kategori());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Gagal mengubah kategori: "
                    + e.getMessage());
            return false;
        }
    }

    // Menghapus kategori
    public boolean delete(int id) {
        String sql = "DELETE FROM kategori WHERE id_kategori = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Gagal menghapus kategori: "
                    + e.getMessage());
            return false;
        }
    }
}