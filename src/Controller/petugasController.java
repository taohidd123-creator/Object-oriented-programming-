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
        view.getTbl_petugas().setModel(tableModel);
    }

    public void clearForm() {
        view.getTxt_idpetugas().setText("");
        view.getTxt_namapetugas().setText("");
        view.getTxt_username_pet().setText("");
        view.getTxt_password_pet().setText("");
        view.getTbl_petugas().clearSelection();
    }

    public void tampilData() {
        List<petugas> list = dao.getAll();
        tableModel.setRowCount(0);
        int no = 1;
        for (petugas p : list) {
            Object[] row = {
                no++,
                p.getId_petugas(),
                p.getNamaPetugas(),
                p.getUsernamePetugas(),
                p.getPasswordPetugas()
            };
            tableModel.addRow(row);
        }
    }

    public void setTableClick() {
        view.getTbl_petugas().getSelectionModel().addListSelectionListener(e -> {
            int row = view.getTbl_petugas().getSelectedRow();
            if (row != -1) {
                view.getTxt_idpetugas().setText(tableModel.getValueAt(row, 1).toString());
                view.getTxt_namapetugas().setText(tableModel.getValueAt(row, 2).toString());
                view.getTxt_username_pet().setText(tableModel.getValueAt(row, 3).toString());
                view.getTxt_password_pet().setText(tableModel.getValueAt(row, 4).toString());
            }
        });
    }

    public void simpanData() {
        petugas p = new petugas();
        p.setId_petugas(view.getTxt_idpetugas().getText());
        p.setNamaPetugas(view.getTxt_namapetugas().getText());
        p.setUsernamePetugas(view.getTxt_username_pet().getText());
        p.setPasswordPetugas(view.getTxt_password_pet().getText());

        if (dao.insert(p)) {
            JOptionPane.showMessageDialog(view, "Data petugas tersimpan!");
            tampilData();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(view, "Gagal menyimpan petugas");
        }
    }

    public void updateData() {
        int baris = view.getTbl_petugas().getSelectedRow();
        if (baris != -1) {
            petugas p = new petugas();
            p.setId_petugas(view.getTxt_idpetugas().getText());
            p.setNamaPetugas(view.getTxt_namapetugas().getText());
            p.setUsernamePetugas(view.getTxt_username_pet().getText());
            p.setPasswordPetugas(view.getTxt_password_pet().getText());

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
        int baris = view.getTbl_petugas().getSelectedRow();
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
        view.getBtn_simpan_petugas().addActionListener(e -> simpanData());
        view.getBtn_ubah_petugas().addActionListener(e -> updateData());
        view.getBtn_hapus_petugas().addActionListener(e -> hapusData());
    }
}
