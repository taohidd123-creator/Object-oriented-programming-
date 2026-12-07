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
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class produkController {
    private produkView view;
    private DefaultTableModel tableModel;
    private produkDao dao;
    private kategoriDao katDao;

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
        );
        view.getTabel_Produk().setModel(tableModel);
    }

    public void loadComboKategori() {
        view.getCmb_kategori().removeAllItems();
        List<kategori> listKat = katDao.getAllKategori();
        for (kategori k : listKat) {
            view.getCmb_kategori().addItem(k.getNamaKategori());
        }
    }

    public void clearForm() {
        view.getTxt_idProduk().setText("");
        view.getTxt_namaProduk().setText("");
        if (view.getCmb_kategori().getItemCount() > 0) {
            view.getCmb_kategori().setSelectedIndex(0);
        }
        view.getTxt_harga().setText("");
        view.getTxt_stok().setText("");
        view.getTabel_Produk().clearSelection();
    }

    public void tampilData() {
        List<produk> list = dao.getAllProduk();
        isiTabel(list);
    }

    private void isiTabel(List<produk> list) {
        tableModel.setRowCount(0);
        int no = 1;
        for (produk p : list) {
            Object[] row = {
                no++,
                p.getIdProduk(),
                p.getNamaProduk(),
                p.getKategori(),
                p.getHarga(),
                p.getStok()
            };
            tableModel.addRow(row);
        }
    }

    public void setTableClick() {
        view.getTabel_Produk().getSelectionModel().addListSelectionListener(e -> {
            int row = view.getTabel_Produk().getSelectedRow();
            if (row != -1) {
                view.getTxt_idProduk().setText(tableModel.getValueAt(row, 1).toString());
                view.getTxt_namaProduk().setText(tableModel.getValueAt(row, 2).toString());
                view.getCmb_kategori().setSelectedItem(tableModel.getValueAt(row, 3).toString());
                view.getTxt_harga().setText(tableModel.getValueAt(row, 4).toString());
                view.getTxt_stok().setText(tableModel.getValueAt(row, 5).toString());
            }
        });
    }

    public void setSearchListener() {
        view.getTxt_cariProduk().addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String keyword = view.getTxt_cariProduk().getText();
                List<produk> list = dao.cariProduk(keyword);
                isiTabel(list);
            }
        });
    }

    public void simpanData() {
        produk p = new produk();
        p.setIdProduk(view.getTxt_idProduk().getText());
        p.setNamaProduk(view.getTxt_namaProduk().getText());
        p.setKategori(view.getCmb_kategori().getSelectedItem().toString());
        p.setHarga(Double.parseDouble(view.getTxt_harga().getText()));
        p.setStok(Integer.parseInt(view.getTxt_stok().getText()));

        if (dao.insert(p)) {
            JOptionPane.showMessageDialog(view, "Data produk tersimpan!");
            tampilData();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(view, "Gagal menyimpan produk");
        }
    }

    public void updateData() {
        int baris = view.getTabel_Produk().getSelectedRow();
        if (baris != -1) {
            produk p = new produk();
            p.setIdProduk(view.getTxt_idProduk().getText());
            p.setNamaProduk(view.getTxt_namaProduk().getText());
            p.setKategori(view.getCmb_kategori().getSelectedItem().toString());
            p.setHarga(Double.parseDouble(view.getTxt_harga().getText()));
            p.setStok(Integer.parseInt(view.getTxt_stok().getText()));

            if (dao.update(p)) {
                JOptionPane.showMessageDialog(view, "Data produk terupdate!");
                tampilData();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(view, "Gagal mengupdate produk");
            }
        } else {
            JOptionPane.showMessageDialog(view, "Pilih baris produk yang ingin diubah");
        }
    }

    public void hapusData() {
        int baris = view.getTabel_Produk().getSelectedRow();
        if (baris != -1) {
            String id = tableModel.getValueAt(baris, 1).toString();
            if (dao.delete(id)) {
                JOptionPane.showMessageDialog(view, "Data produk dihapus!");
                tampilData();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(view, "Gagal menghapus produk");
            }
        } else {
            JOptionPane.showMessageDialog(view, "Pilih baris produk yang ingin dihapus");
        }
    }

    public void setButtonListener() {
        view.getBtn_simpan().addActionListener(e -> simpanData());
        view.getBtn_ubah().addActionListener(e -> updateData());
        view.getBtn_hapus().addActionListener(e -> hapusData());
    }
}
