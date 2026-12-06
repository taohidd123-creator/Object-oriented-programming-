/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controller;

import model.petugas;
import dao.petugasDao;
import View.petugasView;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class petugasController {
    private petugasView view;
    private DefaultTableModel tableModel;
    private petugasDao dao;

    public petugasController(petugasView v) {
        this.view = v;
        this.dao = new petugasDao();
        initTableModel();
        tampilData();
        setTableClick();
        setButtonListener();
    }

    private void initTableModel() {
        tableModel = new DefaultTableModel(
            new Object[]{"NO", "ID Petugas", "Nama", "Username", "Password"}, 0
        );
        view.getTabel_Petugas().setModel(tableModel);
    }

    public void clearForm() {
        view.getTxt_idPetugas().setText("");
        view.getTxt_nama().setText("");
        view.getTxt_username().setText("");
        view.getTxt_password().setText("");
        view.getTabel_Petugas().clearSelection();
    }

    public void tampilData() {
        List<petugas> list = dao.getAllPetugas();
        tableModel.setRowCount(0);
        int no = 1;
        for (petugas p : list) {
            Object[] row = {
                no++,
                p.getIdPetugas(),
                p.getNama(),
                p.getUsername(),
                p.getPassword()
            };
            tableModel.addRow(row);
        }
    }

    public void setTableClick() {
        view.getTabel_Petugas().getSelectionModel().addListSelectionListener(e -> {
            int row = view.getTabel_Petugas().getSelectedRow();
            if (row != -1) {
                view.getTxt_idPetugas().setText(tableModel.getValueAt(row, 1).toString());
                view.getTxt_nama().setText(tableModel.getValueAt(row, 2).toString());
                view.getTxt_username().setText(tableModel.getValueAt(row, 3).toString());
                view.getTxt_password().setText(tableModel.getValueAt(row, 4).toString());
            }
        });
    }

    public void simpanData() {
        petugas p = new petugas();
        p.setIdPetugas(view.getTxt_idPetugas().getText());
        p.setNama(view.getTxt_nama().getText());
        p.setUsername(view.getTxt_username().getText());
        p.setPassword(view.getTxt_password().getText());

        if (dao.insert(p)) {
            JOptionPane.showMessageDialog(view, "Data petugas tersimpan!");
            tampilData();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(view, "Gagal menyimpan petugas");
        }
    }

    public void updateData() {
        int baris = view.getTabel_Petugas().getSelectedRow();
        if (baris != -1) {
            petugas p = new petugas();
            p.setIdPetugas(view.getTxt_idPetugas().getText());
            p.setNama(view.getTxt_nama().getText());
            p.setUsername(view.getTxt_username().getText());
            p.setPassword(view.getTxt_password().getText());

            if (dao.update(p)) {
                JOptionPane.showMessageDialog(view, "Data petugas terupdate!");
                tampilData();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(view, "Gagal mengupdate petugas");
            }
        } else {
            JOptionPane.showMessageDialog(view, "Pilih baris petugas yang ingin diubah");
        }
    }

    public void hapusData() {
        int baris = view.getTabel_Petugas().getSelectedRow();
        if (baris != -1) {
            String id = tableModel.getValueAt(baris, 1).toString();
            if (dao.delete(id)) {
                JOptionPane.showMessageDialog(view, "Data petugas dihapus!");
                tampilData();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(view, "Gagal menghapus petugas");
            }
        } else {
            JOptionPane.showMessageDialog(view, "Pilih baris petugas yang ingin dihapus");
        }
    }

    public void setButtonListener() {
        view.getBtn_simpan().addActionListener(e -> simpanData());
        view.getBtn_ubah().addActionListener(e -> updateData());
        view.getBtn_hapus().addActionListener(e -> hapusData());
    }
}
