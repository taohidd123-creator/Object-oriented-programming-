/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controller;

import model.produk;
import model.kategori;
import dao.produkDao;
import dao.kategoriDao;
import View.produkView;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class produkController {
    private produkView view;
    private DefaultTableModel tableModel;
    private produkDao dao;
    private kategoriDao katDao;

    // Daftar kategori, urutannya sama dengan isi combo box
    private List<kategori> daftarKategori = new ArrayList<>();

    public produkController(produkView v) {
        this.view = v;
        this.dao = new produkDao();
        this.katDao = new kategoriDao();
        initTableModel();
        loadComboKategori();
        tampilData();
        setTableClick();
        setSearchListener();
        setButtonListener();
    }

    private void initTableModel() {
        tableModel = new DefaultTableModel(
            new Object[]{"NO", "ID Produk", "Nama Produk", "Kategori", "Harga", "Stok"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        view.getTbl_produk().setModel(tableModel);
    }

    public void loadComboKategori() {
        view.getCmb_kategori().removeAllItems();
        daftarKategori = katDao.getAll();
        for (kategori k : daftarKategori) {
            view.getCmb_kategori().addItem(k.getNamaKategori());
        }
    }

    public void clearForm() {
        view.getTxt_idproduk().setText("");
        view.getTxt_namaproduk().setText("");
        if (view.getCmb_kategori().getItemCount() > 0) {
            view.getCmb_kategori().setSelectedIndex(0);
        }
        view.getTxt_harga().setText("");
        view.getTxt_stok().setText("");
        view.getTbl_produk().clearSelection();
    }

    public void tampilData() {
        loadComboKategori();
        isiTabel(dao.getAll());
    }

    private void isiTabel(List<produk> list) {
        tableModel.setRowCount(0);
        int no = 1;
        for (produk p : list) {
            Object[] row = {
                no++,
                p.getId_produk(),
                p.getNamaProduk(),
                p.getNamaKategori(),
                p.getHargaProduk(),
                p.getStok()
            };
            tableModel.addRow(row);
        }
    }

    public void setTableClick() {
        view.getTbl_produk().getSelectionModel().addListSelectionListener(e -> {
            int row = view.getTbl_produk().getSelectedRow();
            if (row != -1) {
                view.getTxt_idproduk().setText(tableModel.getValueAt(row, 1).toString());
                view.getTxt_namaproduk().setText(tableModel.getValueAt(row, 2).toString());
                Object kat = tableModel.getValueAt(row, 3);
                if (kat != null) {
                    view.getCmb_kategori().setSelectedItem(kat.toString());
                }
                view.getTxt_harga().setText(tableModel.getValueAt(row, 4).toString());
                view.getTxt_stok().setText(tableModel.getValueAt(row, 5).toString());
            }
        });
    }

    public void setSearchListener() {
        view.getTxt_cariprodk().addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String keyword = view.getTxt_cariprodk().getText();
                isiTabel(dao.cariProduk(keyword));
            }
        });
    }

    // Membaca & memvalidasi isian form. Mengembalikan null bila ada yang salah.
    private produk bacaForm() {
        String id = view.getTxt_idproduk().getText().trim();
        String nama = view.getTxt_namaproduk().getText().trim();
        String harga = view.getTxt_harga().getText().trim();
        int idx = view.getCmb_kategori().getSelectedIndex();

        if (nama.isEmpty() || harga.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Nama produk dan harga tidak boleh kosong");
            return null;
        }
        if (idx < 0 || idx >= daftarKategori.size()) {
            JOptionPane.showMessageDialog(view, "Pilih kategori terlebih dahulu (tambah dulu di menu Kategori)");
            return null;
        }

        produk p = new produk();
        try {
            if (!id.isEmpty()) {
                p.setId_produk(Integer.parseInt(id));
            }
            p.setHargaProduk(new BigDecimal(harga));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(view, "ID produk dan harga harus berupa angka");
            return null;
        }
        p.setNamaProduk(nama);
        p.setId_kategori(daftarKategori.get(idx).getId_kategori());
        return p;
    }

    // Stok: kosong dianggap 0. Mengembalikan -1 bila tidak valid.
    private int bacaStok() {
        String teks = view.getTxt_stok().getText().trim();
        if (teks.isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(teks);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(view, "Stok harus berupa angka bulat");
            return -1;
        }
    }

    public void simpanData() {
        produk p = bacaForm();
        if (p == null) return;
        int stok = bacaStok();
        if (stok < 0) return;

        if (dao.insert(p, stok)) {
            JOptionPane.showMessageDialog(view, "Data produk tersimpan!");
            tampilData();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(view, "Gagal menyimpan produk (ID mungkin sudah dipakai)");
        }
    }

    public void updateData() {
        int baris = view.getTbl_produk().getSelectedRow();
        if (baris == -1) {
            JOptionPane.showMessageDialog(view, "Pilih baris produk yang ingin diubah");
            return;
        }

        produk p = bacaForm();
        if (p == null) return;
        // ID produk diambil dari baris terpilih supaya tidak bisa berubah
        p.setId_produk(Integer.parseInt(tableModel.getValueAt(baris, 1).toString()));
        int stok = bacaStok();
        if (stok < 0) return;

        if (dao.update(p, stok)) {
            JOptionPane.showMessageDialog(view, "Data produk terupdate!");
            tampilData();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(view, "Gagal mengupdate produk");
        }
    }

    public void hapusData() {
        int baris = view.getTbl_produk().getSelectedRow();
        if (baris == -1) {
            JOptionPane.showMessageDialog(view, "Pilih baris produk yang ingin dihapus");
            return;
        }

        int id = Integer.parseInt(tableModel.getValueAt(baris, 1).toString());
        if (dao.delete(id)) {
            JOptionPane.showMessageDialog(view, "Data produk dihapus!");
            tampilData();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(view, "Gagal menghapus produk (sudah pernah terjual?)");
        }
    }

    public void setButtonListener() {
        view.getBtn_simpan_produk().addActionListener(e -> simpanData());
        view.getBtn_ubah_produk().addActionListener(e -> updateData());
        view.getBtn_hapus_produk().addActionListener(e -> hapusData());
    }
}
