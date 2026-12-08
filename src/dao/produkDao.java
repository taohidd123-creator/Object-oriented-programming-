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
import java.util.ArrayList;
import java.util.List;

public class produkDao {

    // Stok tersedia = total stok masuk - total terjual (detailtransaksi)
    private static final String STOK_TERSEDIA =
            "(COALESCE((SELECT SUM(s.jumlah_stok) FROM stok s WHERE s.id_produk = p.id_produk), 0)"
          + " - COALESCE((SELECT SUM(d.jumlah) FROM detailtransaksi d WHERE d.id_produk = p.id_produk), 0))";

    private static final String SELECT_PRODUK =
        "SELECT p.id_produk, p.nama_produk, p.id_kategori, "
      + "p.id_supplier, p.harga, "
      + "k.nama_kategori, "
      + "s.nama_supplier, "
      + STOK_TERSEDIA + " AS stok "
      + "FROM produk p "
      + "LEFT JOIN kategori k ON k.id_kategori = p.id_kategori "
      + "LEFT JOIN supplier s ON s.id_supplier = p.id_supplier ";
    
    private produk baca(ResultSet rs) throws SQLException {
    produk p = new produk(
        rs.getInt("id_produk"),
        rs.getString("nama_produk"),
        rs.getInt("id_kategori"),
        rs.getBigDecimal("harga"),
        rs.getString("id_supplier")
    );

    p.setNamaKategori(rs.getString("nama_kategori"));
    p.setNamaSupplier(rs.getString("nama_supplier"));
    p.setStok(rs.getInt("stok"));

    return p;
}

 
    public List<produk> getAll() {
        return query(SELECT_PRODUK + "ORDER BY p.id_produk", null);
    }

    // Mencari produk berdasarkan nama / ID
    public List<produk> cariProduk(String keyword) {
        return query(SELECT_PRODUK
                + "WHERE p.nama_produk LIKE ? OR CAST(p.id_produk AS TEXT) LIKE ? "
                + "ORDER BY p.id_produk",
                "%" + keyword.trim() + "%");
    }

    private List<produk> query(String sql, String like) {
        List<produk> list = new ArrayList<>();

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (like != null) {
                ps.setString(1, like);
                ps.setString(2, like);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(baca(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Gagal mengambil produk: " + e.getMessage());
        }

        return list;
    }

    // Mengambil produk berdasarkan ID
    public produk getById(int id) {
        String sql = SELECT_PRODUK + "WHERE p.id_produk = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return baca(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Gagal mencari produk: " + e.getMessage());
        }

        return null;
    }

    // Stok produk yang masih tersedia untuk dijual
    public int getStokTersedia(int idProduk) {
        produk p = getById(idProduk);
        return p == null ? 0 : p.getStok();
    }

    // Menambahkan produk. id_produk = 0 -> otomatis.
    // Stok diisi lewat menu Kelola Stok.
    public boolean insert(produk p) {
    boolean pakaiId = p.getId_produk() > 0;

    String sql = pakaiId
            ? "INSERT INTO produk "
              + "(id_produk, nama_produk, id_kategori, id_supplier, harga) "
              + "VALUES (?, ?, ?, ?, ?)"
            : "INSERT INTO produk "
              + "(nama_produk, id_kategori, id_supplier, harga) "
              + "VALUES (?, ?, ?, ?)";

    try (Connection conn = koneksi.getConnection()) {
        conn.setAutoCommit(false);

        try {
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                int i = 1;

                if (pakaiId) {
                    ps.setInt(i++, p.getId_produk());
                }

                ps.setString(i++, p.getNamaProduk());
                ps.setInt(i++, p.getId_kategori());
                ps.setString(i++, p.getSupplier());
                ps.setBigDecimal(i, p.getHargaProduk());

                ps.executeUpdate();
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            conn.rollback();
            throw e;
        }

    } catch (SQLException e) {
        System.out.println("Gagal menambahkan produk: " + e.getMessage());
        return false;
    }
}

    // Mengubah data produk (stok diatur lewat menu Kelola Stok)
    public boolean update(produk p) {
    String sql = "UPDATE produk SET "
               + "id_kategori = ?, "
               + "id_supplier = ?, "
               + "nama_produk = ?, "
               + "harga = ? "
               + "WHERE id_produk = ?";

    try (Connection conn = koneksi.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setInt(1, p.getId_kategori());
        ps.setString(2, p.getSupplier());
        ps.setString(3, p.getNamaProduk());
        ps.setBigDecimal(4, p.getHargaProduk());
        ps.setInt(5, p.getId_produk());

        return ps.executeUpdate() > 0;

    } catch (SQLException e) {
        System.out.println("Gagal mengubah produk: " + e.getMessage());
        return false;
    }
}

    // Menghapus produk (beserta riwayat stoknya). Gagal bila sudah pernah terjual.
    public boolean delete(int id) {
        try (Connection conn = koneksi.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM stok WHERE id_produk = ?")) {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                }
                int dihapus;
                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM produk WHERE id_produk = ?")) {
                    ps.setInt(1, id);
                    dihapus = ps.executeUpdate();
                }
                conn.commit();
                return dihapus > 0;

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }

        } catch (SQLException e) {
            System.out.println("Gagal menghapus produk: " + e.getMessage());
            return false;
        }
    }

    // Jumlah produk (untuk dashboard)
    public int count() {
        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM produk");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            System.out.println("Gagal menghitung produk: " + e.getMessage());
            return 0;
        }
    }
}
