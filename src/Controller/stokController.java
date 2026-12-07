/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controller;

import View.stokView;
import model.stok;
import model.produk;

import dao.stokDao;
import dao.produkDao;

import java.sql.Date;
import java.util.List;
import java.util.ArrayList;

import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class stokController {

    private stokView view;
    private stokDao stokDao;
    private produkDao produkDao;

    // Menyimpan ID stok sesuai urutan baris JTable
    private List<Integer> daftarIdStok = new ArrayList<>();

    public stokController(stokView view) {
        this.view = view;
        this.stokDao = new stokDao();
        this.produkDao = new produkDao();

        // Hubungkan tombol dengan method
        initAction();

        // Tampilkan produk dan data stok
        tampilComboProduk();
        tampilDataStok();
    }

    // ================= ACTION BUTTON =================

    private void initAction() {

        view.getBtn_simpan_stok().addActionListener(e -> simpan());

        view.getBtn_ubah_stok().addActionListener(e -> ubah());

    

        view.getTbl_stok().getSelectionModel()
                .addListSelectionListener(e -> {

                    if (!e.getValueIsAdjusting()) {
                        pilihDataTabel();
                    }
                });
    }

    // ================= COMBOBOX PRODUK =================

    private void tampilComboProduk() {

        view.getCmb_produk().removeAllItems();

        List<produk> daftarProduk = produkDao.getAll();

        for (produk p : daftarProduk) {
            view.getCmb_produk().addItem(p.getNamaProduk());
        }

        view.getCmb_produk().setSelectedIndex(-1);
    }

    // ================= TAMPIL DATA STOK =================

    private void tampilDataStok() {

    DefaultTableModel model =
            (DefaultTableModel) view.getTbl_stok().getModel();

    model.setRowCount(0);
    daftarIdStok.clear();

    List<Object[]> data = stokDao.getDataTabel();

    int no = 1;

    for (Object[] row : data) {

        int idStok = ((Number) row[0]).intValue();
        String namaProduk = String.valueOf(row[1]);
        int jumlah = ((Number) row[2]).intValue();
        Object tanggal = row[3];

        daftarIdStok.add(idStok);

        model.addRow(new Object[]{
            no++,
            namaProduk,
            jumlah,
            tanggal
        });
    }
}

    private void simpan() {

        try {

            produk p = (produk) view.getCmb_produk()
                    .getSelectedItem();

            if (p == null) {
                JOptionPane.showMessageDialog(
                        view,
                        "Silakan pilih produk terlebih dahulu!"
                );
                return;
            }

            String jumlahText = view.getTxt_jumlahstok()
                    .getText().trim();

            if (jumlahText.isEmpty()) {
                JOptionPane.showMessageDialog(
                        view,
                        "Jumlah stok belum diisi!"
                );
                return;
            }

            int jumlah = Integer.parseInt(jumlahText);

            if (jumlah <= 0) {
                JOptionPane.showMessageDialog(
                        view,
                        "Jumlah stok harus lebih dari 0!"
                );
                return;
            }

            java.util.Date tanggal =
                    view.getTxt_tanggalStok().getDate();

            if (tanggal == null) {
                JOptionPane.showMessageDialog(
                        view,
                        "Tanggal stok belum dipilih!"
                );
                return;
            }

            Date tanggalSQL = new Date(tanggal.getTime());

            stok s = new stok(
                    0,
                    p.getId_produk(),
                    jumlah,
                    tanggalSQL
            );

            if (stokDao.insert(s)) {

                JOptionPane.showMessageDialog(
                        view,
                        "Data stok berhasil disimpan!"
                );

                tampilDataStok();
                reset();

            } else {

                JOptionPane.showMessageDialog(
                        view,
                        "Data stok gagal disimpan!"
                );
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    view,
                    "Jumlah stok harus berupa angka!"
            );
        }
    }

    // MENCARI PRODUK BERDASARKAN NAMA
private produk cariProduk(String namaProduk) {

    List<produk> daftarProduk = produkDao.getAll();

    for (produk p : daftarProduk) {

        if (p.getNamaProduk().equals(namaProduk)) {
            return p;
        }
    }

    return null;
}

    private void pilihDataTabel() {

        int baris = view.getTbl_stok().getSelectedRow();

        if (baris == -1) {
            return;
        }

        int idStok = daftarIdStok.get(baris);

        stok s = stokDao.getById(idStok);

        if (s == null) {
            return;
        }

        // Pilih produk sesuai ID
        for (int i = 0;
                i < view.getCmb_produk().getItemCount();
                i++) {
            
            String namaProduk = view.getCmb_produk().getItemAt(i);
            produk p = cariProduk(namaProduk);

            if (p.getId_produk() == s.getId_produk()) {
                view.getCmb_produk().setSelectedIndex(i);
                break;
            }
        }

        view.getTxt_jumlahstok().setText(
                String.valueOf(s.getJumlahStok())
        );

        if (s.getTanggal() != null) {
            view.getTxt_tanggalStok().setDate(
                    new java.util.Date(
                            s.getTanggal().getTime()
                    )
            );
        }
    }

    // ================= UBAH =================

    private void ubah() {

        int baris = view.getTbl_stok().getSelectedRow();

        if (baris == -1) {
            JOptionPane.showMessageDialog(
                    view,
                    "Pilih data stok yang ingin diubah!"
            );
            return;
        }

        try {

            produk p = (produk) view.getCmb_produk()
                    .getSelectedItem();

            if (p == null) {
                JOptionPane.showMessageDialog(
                        view,
                        "Silakan pilih produk!"
                );
                return;
            }

            String jumlahText = view.getTxt_jumlahstok()
                    .getText().trim();

            if (jumlahText.isEmpty()) {
                JOptionPane.showMessageDialog(
                        view,
                        "Jumlah stok belum diisi!"
                );
                return;
            }

            int jumlah = Integer.parseInt(jumlahText);

            if (jumlah <= 0) {
                JOptionPane.showMessageDialog(
                        view,
                        "Jumlah stok harus lebih dari 0!"
                );
                return;
            }

            java.util.Date tanggal =
                    view.getTxt_tanggalStok().getDate();

            if (tanggal == null) {
                JOptionPane.showMessageDialog(
                        view,
                        "Tanggal stok belum dipilih!"
                );
                return;
            }

            int idStok = daftarIdStok.get(baris);

            Date tanggalSQL = new Date(tanggal.getTime());

            stok s = new stok(
                    idStok,
                    p.getId_produk(),
                    jumlah,
                    tanggalSQL
            );

            if (stokDao.update(s)) {

                JOptionPane.showMessageDialog(
                        view,
                        "Data stok berhasil diubah!"
                );

                tampilDataStok();
                reset();

            } else {

                JOptionPane.showMessageDialog(
                        view,
                        "Data stok gagal diubah!"
                );
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    view,
                    "Jumlah stok harus berupa angka!"
            );
        }
    }

    // ================= HAPUS =================

    private void hapus() {

        int baris = view.getTbl_stok().getSelectedRow();

        if (baris == -1) {
            JOptionPane.showMessageDialog(
                    view,
                    "Pilih data stok yang ingin dihapus!"
            );
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
                view,
                "Yakin ingin menghapus data stok ini?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi == JOptionPane.YES_OPTION) {

            int idStok = daftarIdStok.get(baris);

            if (stokDao.delete(idStok)) {

                JOptionPane.showMessageDialog(
                        view,
                        "Data stok berhasil dihapus!"
                );

                tampilDataStok();
                reset();

            } else {

                JOptionPane.showMessageDialog(
                        view,
                        "Data stok gagal dihapus!"
                );
            }
        }
    }

    // ================= RESET =================

    private void reset() {

        view.getCmb_produk().setSelectedIndex(-1);

        view.getTxt_jumlahstok().setText("");

        view.getTxt_tanggalStok().setDate(null);

        view.getTbl_stok().clearSelection();
    }
}
