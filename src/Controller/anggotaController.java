/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controller;

import model.anggota;
import dao.anggotaDao;
import View.anggotaView;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class anggotaController {
    private anggotaView view;
    private DefaultTableModel tableModel;
    private anggotaDao dao;

    public anggotaController(anggotaView v) {
        this.view = v;
        this.dao = new anggotaDao();
        initTableModel();
        tampilData();
        setTableClick();
        setButtonListener();
    }

    private void initTableModel() {
        tableModel = new DefaultTableModel(
            new Object[]{"NO", "ID Anggota", "Nama", "Alamat", "No. Telp"}, 0
        );
        view.getTbl_anggota().setModel(tableModel);
    }

    public void clearForm() {
        view.getTxtid_anggota().setText("");
        view.getTxt_nama().setText("");
        view.getTxt_alamat().setText("");
        view.getTxt_nomortelp_ang().setText("");
        view.getTbl_anggota().clearSelection();
    }

    public void tampilData() {
        List<anggota> list = dao.getAll();
        tableModel.setRowCount(0);
        int no = 1;
        for (anggota a : list) {
            Object[] row = {
                no++,
                a.getId_anggota(),
                a.getNamaAnggota(),
                a.getAlamatAnggota(),
                a.getNoTelp()
            };
            tableModel.addRow(row);
        }
    }

    public void setTableClick() {
        view.getTbl_anggota().getSelectionModel().addListSelectionListener(e -> {
            int row = view.getTbl_anggota().getSelectedRow();
            if (row != -1) {
                view.getTxtid_anggota().setText(tableModel.getValueAt(row, 1).toString());
                view.getTxt_nama().setText(tableModel.getValueAt(row, 2).toString());
                view.getTxt_alamat().setText(tableModel.getValueAt(row, 3).toString());
                view.getTxt_nomortelp_ang().setText(tableModel.getValueAt(row, 4).toString());
            }
        });
    }

    public void simpanData() {
        anggota a = new anggota();
        a.setId_anggota(view.getTxtid_anggota().getText());
        a.setNamaAnggota(view.getTxt_nama().getText());
        a.setAlamatAnggota(view.getTxt_alamat().getText());
        a.setNoTelp(view.getTxt_nomortelp_ang().getText());

        if (dao.insert(a)) {
            JOptionPane.showMessageDialog(view, "Data anggota tersimpan!");
            tampilData();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(view, "Gagal menyimpan data anggota");
        }
    }

    public void updateData() {
        int baris = view.getTbl_anggota().getSelectedRow();
        if (baris != -1) {
            anggota a = new anggota();
            a.setId_anggota(view.getTxtid_anggota().getText());
            a.setNamaAnggota(view.getTxt_nama().getText());
            a.setAlamatAnggota(view.getTxt_alamat().getText());
            a.setNoTelp(view.getTxt_nomortelp_ang().getText());

            if (dao.update(a)) {
                JOptionPane.showMessageDialog(view, "Data anggota terupdate!");
                tampilData();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(view, "Gagal mengupdate data anggota");
            }
        } else {
            JOptionPane.showMessageDialog(view, "Pilih baris data yang ingin diubah");
        }
    }

    public void hapusData() {
        int baris = view.getTbl_anggota().getSelectedRow();
        if (baris != -1) {
            String id = tableModel.getValueAt(baris, 1).toString();
            if (dao.delete(id)) {
                JOptionPane.showMessageDialog(view, "Data anggota dihapus!");
                tampilData();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(view, "Gagal menghapus data anggota");
            }
        } else {
            JOptionPane.showMessageDialog(view, "Pilih baris data yang ingin dihapus");
        }
    }

    public void setButtonListener() {
        view.getBtn_simpan_ang().addActionListener(e -> simpanData());
        view.getBtn_ubah_ang().addActionListener(e -> updateData());
        view.getBtn_hapus_ang().addActionListener(e -> hapusData());
    }
}