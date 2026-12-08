/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controller;

import model.produk;
import model.kategori;
import dao.produkDao;
import dao.kategoriDao;
import model.supplier;
import dao.supplierDao;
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
    private supplierDao supDao;
    
    
    private List<supplier> daftarSupplier = new ArrayList<>();
    private List<kategori> daftarKategori = new ArrayList<>();

    public produkController(produkView v) {
    this.view = v;
    this.dao = new produkDao();
    this.katDao = new kategoriDao();
    this.supDao = new supplierDao();

    initTableModel();
    loadComboKategori();
    loadComboSupplier();
    tampilData();
    setTableClick();
    setSearchListener();
    setButtonListener();
}

    private void initTableModel() {
        tableModel = new DefaultTableModel(
            new Object[]{"ID Produk", "Nama Produk", "Kategori", "Harga", "Stok", "Supplier"}, 0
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
        if (view.getCmb_supplier().getItemCount() > 0) {
            view.getCmb_supplier().setSelectedIndex(0);}
        
        view.getTxt_harga().setText("");
        view.getTbl_produk().clearSelection();
    }

    public void tampilData() {
        loadComboKategori();
        isiTabel(dao.getAll());
    }

    private void isiTabel(List<produk> list) {
        tableModel.setRowCount(0);
       
        for (produk p : list) {
            Object[] row = {
               
                p.getId_produk(),
                p.getNamaProduk(),
                p.getNamaKategori(),
                p.getHargaProduk(),
                p.getStok(),
                p.getNamaSupplier()
            };
            tableModel.addRow(row);
        }
    }

    public void setTableClick() {
    view.getTbl_produk().getSelectionModel().addListSelectionListener(e -> {

        if (e.getValueIsAdjusting()) return;

        int row = view.getTbl_produk().getSelectedRow();

        if (row != -1) {

            view.getTxt_idproduk().setText(
                tableModel.getValueAt(row, 0).toString()
            );

            view.getTxt_namaproduk().setText(
                tableModel.getValueAt(row, 1).toString()
            );

            view.getCmb_kategori().setSelectedItem(
                tableModel.getValueAt(row, 2).toString()
            );

            view.getTxt_harga().setText(
                tableModel.getValueAt(row, 3).toString()
            );

            Object supplier = tableModel.getValueAt(row, 5);

            if (supplier != null) {
                view.getCmb_supplier().setSelectedItem(
                    supplier.toString()
                );
            }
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
        int idxSupplier = view.getCmb_supplier().getSelectedIndex();

        if (nama.isEmpty() || harga.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Nama produk dan harga tidak boleh kosong");
            return null;
        }
        if (idx < 0 || idx >= daftarKategori.size()) {
            JOptionPane.showMessageDialog(view, "Pilih kategori terlebih dahulu (tambah dulu di menu Kategori)");
            return null;
        }
        if (idxSupplier < 0 || idxSupplier >= daftarSupplier.size()) {
        JOptionPane.showMessageDialog(view, "Pilih supplier terlebih dahulu");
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
        p.setSupplier(daftarSupplier.get(idxSupplier).getId_supplier());
        return p;
    }

    public void simpanData() {
        produk p = bacaForm();
        if (p == null) return;

        if (dao.insert(p)) {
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
        p.setId_produk(Integer.parseInt(tableModel.getValueAt(baris, 0).toString()));

        if (dao.update(p)) {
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

        int id = Integer.parseInt(tableModel.getValueAt(baris, 0).toString());
        if (dao.delete(id)) {
            JOptionPane.showMessageDialog(view, "Data produk dihapus!");
            tampilData();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(view, "Gagal menghapus produk (sudah pernah terjual?)");
        }
    }
    public void loadComboSupplier() {
        view.getCmb_supplier().removeAllItems();

        daftarSupplier = supDao.getAll();

        for (supplier s : daftarSupplier) {
            view.getCmb_supplier().addItem(s.getNamaSupplier());
        }
    }

    public void setButtonListener() {
        view.getBtn_simpan_produk().addActionListener(e -> simpanData());
        view.getBtn_ubah_produk().addActionListener(e -> updateData());
        view.getBtn_hapus_produk().addActionListener(e -> hapusData());
    }
}
