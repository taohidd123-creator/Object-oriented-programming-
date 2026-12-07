/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controller;

import model.kategori;
import dao.kategoriDao;
import View.kategoriView;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class kategoriController {
    private kategoriView view;
    private DefaultTableModel tableModel;
    private kategoriDao dao;

    public kategoriController(kategoriView v) {
        this.view = v;
        this.dao = new kategoriDao();
        initTableModel();
        tampilData();
        setTableClick();
        setSearchListener();
        setButtonListener();
    }

    private void initTableModel() {
        tableModel = new DefaultTableModel(
            new Object[]{"NO", "ID Kategori", "Nama Kategori"}, 0
        );
        view.getTbl_kategori().setModel(tableModel);
    }

    public void clearForm() {
        view.getTxt_idkategori().setText("");
        view.getTxt_namakategori().setText("");
        view.getTbl_kategori().clearSelection();
    }

    public void tampilData() {
        List<kategori> list = dao.getAll();
        isiTabel(list);
    }

    private void isiTabel(List<kategori> list) {
        tableModel.setRowCount(0);
        int no = 1;
        for (kategori k : list) {
            Object[] row = {
                no++,
                k.getId_kategori(),
                k.getNamaKategori()
            };
            tableModel.addRow(row);
        }
    }

    public void setTableClick() {
        view.getTbl_kategori().getSelectionModel().addListSelectionListener(e -> {
            int row = view.getTbl_kategori().getSelectedRow();
            if (row != -1) {
                view.getTxt_idkategori().setText(tableModel.getValueAt(row, 1).toString());
                view.getTxt_namakategori().setText(tableModel.getValueAt(row, 2).toString());
            }
        });
    }

    public void setSearchListener() {
        view.getTxt_carikategori().addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String keyword = view.getTxt_carikategori().getText();
                isiTabel(dao.cari(keyword));
            }
        });
    }

    // ID kosong = otomatis (autoincrement). Mengembalikan null bila isian tidak valid.
    private kategori bacaForm(boolean idWajib) {
        String id = view.getTxt_idkategori().getText().trim();
        String nama = view.getTxt_namakategori().getText().trim();

        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Nama kategori tidak boleh kosong");
            return null;
        }

        kategori k = new kategori();
        k.setNamaKategori(nama);

        if (id.isEmpty()) {
            if (idWajib) {
                JOptionPane.showMessageDialog(view, "ID kategori tidak boleh kosong");
                return null;
            }
            return k;
        }

        try {
            k.setId_kategori(Integer.parseInt(id));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(view, "ID kategori harus berupa angka");
            return null;
        }
        return k;
    }

    public void simpanData() {
        kategori k = bacaForm(false);
        if (k == null) return;

        if (dao.insert(k)) {
            JOptionPane.showMessageDialog(view, "Data kategori tersimpan!");
            tampilData();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(view, "Gagal menyimpan kategori (ID mungkin sudah dipakai)");
        }
    }

    public void updateData() {
        int baris = view.getTbl_kategori().getSelectedRow();
        if (baris == -1) {
            JOptionPane.showMessageDialog(view, "Pilih baris kategori yang ingin diubah");
            return;
        }

        kategori k = bacaForm(true);
        if (k == null) return;

        if (dao.update(k)) {
            JOptionPane.showMessageDialog(view, "Data kategori terupdate!");
            tampilData();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(view, "Gagal mengupdate kategori");
        }
    }

    public void hapusData() {
        int baris = view.getTbl_kategori().getSelectedRow();
        if (baris != -1) {
            int id = Integer.parseInt(tableModel.getValueAt(baris, 1).toString());
            if (dao.delete(id)) {
                JOptionPane.showMessageDialog(view, "Data kategori dihapus!");
                tampilData();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(view, "Gagal menghapus kategori (masih dipakai produk?)");
            }
        } else {
            JOptionPane.showMessageDialog(view, "Pilih baris kategori yang ingin dihapus");
        }
    }

    public void setButtonListener() {
        view.getBtn_simpan_kategori().addActionListener(e -> simpanData());
        view.getBtn_ubah_kategori().addActionListener(e -> updateData());
        view.getBtn_hapus_kategori().addActionListener(e -> hapusData());
    }
}
