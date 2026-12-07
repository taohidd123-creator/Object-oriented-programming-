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
        view.getTabel_Kategori().setModel(tableModel);
    }

    public void clearForm() {
        view.getTxt_idKategori().setText("");
        view.getTxt_namaKategori().setText("");
        view.getTabel_Kategori().clearSelection();
    }

    public void tampilData() {
        List<kategori> list = dao.getAllKategori();
        isiTabel(list);
    }

    private void isiTabel(List<kategori> list) {
        tableModel.setRowCount(0);
        int no = 1;
        for (kategori k : list) {
            Object[] row = {
                no++,
                k.getIdKategori(),
                k.getNamaKategori()
            };
            tableModel.addRow(row);
        }
    }

    public void setTableClick() {
        view.getTabel_Kategori().getSelectionModel().addListSelectionListener(e -> {
            int row = view.getTabel_Kategori().getSelectedRow();
            if (row != -1) {
                view.getTxt_idKategori().setText(tableModel.getValueAt(row, 1).toString());
                view.getTxt_namaKategori().setText(tableModel.getValueAt(row, 2).toString());
            }
        });
    }

    public void setSearchListener() {
        view.getTxt_cariKategori().addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String keyword = view.getTxt_cariKategori().getText();
                List<kategori> list = dao.cariKategori(keyword);
                isiTabel(list);
            }
        });
    }

    public void simpanData() {
        kategori k = new kategori();
        k.setIdKategori(view.getTxt_idKategori().getText());
        k.setNamaKategori(view.getTxt_namaKategori().getText());

        if (dao.insert(k)) {
            JOptionPane.showMessageDialog(view, "Data kategori tersimpan!");
            tampilData();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(view, "Gagal menyimpan kategori");
        }
    }

    public void updateData() {
        int baris = view.getTabel_Kategori().getSelectedRow();
        if (baris != -1) {
            kategori k = new kategori();
            k.setIdKategori(view.getTxt_idKategori().getText());
            k.setNamaKategori(view.getTxt_namaKategori().getText());

            if (dao.update(k)) {
                JOptionPane.showMessageDialog(view, "Data kategori terupdate!");
                tampilData();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(view, "Gagal mengupdate kategori");
            }
        } else {
            JOptionPane.showMessageDialog(view, "Pilih baris kategori yang ingin diubah");
        }
    }

    public void hapusData() {
        int baris = view.getTabel_Kategori().getSelectedRow();
        if (baris != -1) {
            String id = tableModel.getValueAt(baris, 1).toString();
            if (dao.delete(id)) {
                JOptionPane.showMessageDialog(view, "Data kategori dihapus!");
                tampilData();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(view, "Gagal menghapus kategori");
            }
        } else {
            JOptionPane.showMessageDialog(view, "Pilih baris kategori yang ingin dihapus");
        }
    }

    public void setButtonListener() {
        view.getBtn_simpan().addActionListener(e -> simpanData());
        view.getBtn_ubah().addActionListener(e -> updateData());
        view.getBtn_hapus().addActionListener(e -> hapusData());
    }
}
