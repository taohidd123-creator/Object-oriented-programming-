/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import config.koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Query untuk halaman laporan.
 * Parameter periode berformat "yyyy-MM" (contoh "2026-12"); null = semua periode.
 */
public class laporanDao {

    // Baris: {tanggal, id_transaksi, total}
    public List<Object[]> getLaporanTransaksi(String periode) {
        String sql = "SELECT tanggal, id_transaksi, total FROM transaksi "
                   + (periode == null ? "" : "WHERE substr(tanggal, 1, 7) = ? ")
                   + "ORDER BY tanggal, id_transaksi";
        return query(sql, periode, 3);
    }

    // Baris: {tanggal, nama_produk, jumlah_stok}
    public List<Object[]> getLaporanStok(String periode) {
        String sql = "SELECT s.tanggal, p.nama_produk, s.jumlah_stok "
                   + "FROM stok s JOIN produk p ON p.id_produk = s.id_produk "
                   + (periode == null ? "" : "WHERE substr(s.tanggal, 1, 7) = ? ")
                   + "ORDER BY s.tanggal, s.id_stok";
        return query(sql, periode, 3);
    }

    // Bulan ("yyyy-MM") yang punya data transaksi atau stok, terbaru dulu
    public List<String> getPeriodeTersedia() {
        List<String> list = new ArrayList<>();
        String sql = "SELECT bulan FROM ("
                   + "SELECT substr(tanggal, 1, 7) AS bulan FROM transaksi "
                   + "UNION SELECT substr(tanggal, 1, 7) AS bulan FROM stok) "
                   + "WHERE bulan IS NOT NULL AND length(bulan) = 7 ORDER BY bulan DESC";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(rs.getString(1));
            }

        } catch (SQLException e) {
            System.out.println("Gagal mengambil periode: " + e.getMessage());
        }

        return list;
    }

    private List<Object[]> query(String sql, String periode, int kolom) {
        List<Object[]> list = new ArrayList<>();

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (periode != null) {
                ps.setString(1, periode);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Object[] baris = new Object[kolom];
                    for (int i = 0; i < kolom; i++) {
                        baris[i] = rs.getObject(i + 1);
                    }
                    list.add(baris);
                }
            }

        } catch (SQLException e) {
            System.out.println("Gagal mengambil laporan: " + e.getMessage());
        }

        return list;
    }
}
