/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import config.koneksi;
import config.tanggalUtil;
import model.produk;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class produkDao {

    // Stok tersedia = total stok masuk - total terjual (detailtransaksi)
    private static final String STOK_TERSEDIA =
            "(COALESCE((SELECT SUM(s.jumlah_stok) FROM stok s WHERE s.id_produk = p.id_produk), 0)"
          + " - COALESCE((SELECT SUM(d.jumlah) FROM detailtransaksi d WHERE d.id_produk = p.id_produk), 0))";

    private static final String SELECT_PRODUK =
            "SELECT p.id_produk, p.nama_produk, p.id_kategori, p.harga, "
          + "k.nama_kategori, " + STOK_TERSEDIA + " AS stok "
          + "FROM produk p LEFT JOIN kategori k ON k.id_kategori = p.id_kategori ";

    private produk baca(ResultSet rs) throws SQLException {
        produk p = new produk(
            rs.getInt("id_produk"),
            rs.getString("nama_produk"),
            rs.getInt("id_kategori"),
            rs.getBigDecimal("harga")
        );
        p.setNamaKategori(rs.getString("nama_kategori"));
        p.setStok(rs.getInt("stok"));
        return p;
    }

    // Mengambil semua data produk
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
    // stokAwal > 0 -> otomatis dicatat sebagai stok masuk hari ini.
    public boolean insert(produk p, int stokAwal) {
        boolean pakaiId = p.getId_produk() > 0;
        String sql = pakaiId
                ? "INSERT INTO produk (id_produk, nama_produk, id_kategori, harga) VALUES (?, ?, ?, ?)"
                : "INSERT INTO produk (nama_produk, id_kategori, harga) VALUES (?, ?, ?)";

        try (Connection conn = koneksi.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int idBaru = p.getId_produk();

                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    int i = 1;
                    if (pakaiId) {
                        ps.setInt(i++, p.getId_produk());
                    }
                    ps.setString(i++, p.getNamaProduk());
                    ps.setInt(i++, p.getId_kategori());
                    ps.setBigDecimal(i, p.getHargaProduk());
                    ps.executeUpdate();
                }

                if (!pakaiId) {
                    try (PreparedStatement ps = conn.prepareStatement("SELECT last_insert_rowid()");
                         ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        idBaru = rs.getInt(1);
                    }
                }

                if (stokAwal > 0) {
                    catatStok(conn, idBaru, stokAwal);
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

    // Mengubah produk. Jika stokBaru berbeda dari stok sekarang,
    // selisihnya dicatat sebagai penyesuaian stok (bisa negatif).
    public boolean update(produk p, int stokBaru) {
        String sql = "UPDATE produk SET "
                   + "id_kategori = ?, nama_produk = ?, harga = ? "
                   + "WHERE id_produk = ?";

        int stokSekarang = getStokTersedia(p.getId_produk());

        try (Connection conn = koneksi.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int diubah;
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, p.getId_kategori());
                    ps.setString(2, p.getNamaProduk());
                    ps.setBigDecimal(3, p.getHargaProduk());
                    ps.setInt(4, p.getId_produk());
                    diubah = ps.executeUpdate();
                }

                int selisih = stokBaru - stokSekarang;
                if (diubah > 0 && selisih != 0) {
                    catatStok(conn, p.getId_produk(), selisih);
                }

                conn.commit();
                return diubah > 0;

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }

        } catch (SQLException e) {
            System.out.println("Gagal mengubah produk: " + e.getMessage());
            return false;
        }
    }

    private void catatStok(Connection conn, int idProduk, int jumlah) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO stok (id_produk, jumlah_stok, tanggal) VALUES (?, ?, ?)")) {
            ps.setInt(1, idProduk);
            ps.setInt(2, jumlah);
            ps.setString(3, tanggalUtil.toSql(new Date()));
            ps.executeUpdate();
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
