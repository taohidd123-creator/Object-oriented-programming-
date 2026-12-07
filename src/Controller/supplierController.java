/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controller;

import model.supplier;
import dao.supplierDao;
import View.supplierView;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class supplierController {
    private supplierView view;
    private DefaultTableModel tableModel;
    private supplierDao dao;

    public supplierController(supplierView v) {
        this.view = v;
        this.dao = new supplierDao();
        initTableModel();
        tampilData();
        setTableClick();
        setButtonListener();
    }

    private void initTableModel() {
        tableModel = new DefaultTableModel(
            new Object[]{"NO", "ID Supplier", "Nama Supplier", "Alamat", "No. Telp"}, 0
        );
        view.getTbl_supplier().setModel(tableModel);
    }

    public void clearForm() {
        view.getTxt_idsupplier().setText("");
        view.getTxt_namasupplier().setText("");
        view.getTxt_alamatsupplier().setText("");
        view.getTxt_notelpsupplier().setText("");
        view.getTbl_supplier().clearSelection();
    }

    public void tampilData() {
        List<supplier> list = dao.getAll();
        tableModel.setRowCount(0);
        int no = 1;
        for (supplier s : list) {
            Object[] row = {
                no++,
                s.getId_supplier(),
                s.getNamaSupplier(),
                s.getAlamat(),
                s.getNoTelp()
            };
            tableModel.addRow(row);
        }
    }

    public void setTableClick() {
        view.getTbl_supplier().getSelectionModel().addListSelectionListener(e -> {
            int row = view.getTbl_supplier().getSelectedRow();
            if (row != -1) {
                view.getTxt_idsupplier().setText(tableModel.getValueAt(row, 1).toString());
                view.getTxt_namasupplier().setText(tableModel.getValueAt(row, 2).toString());
                view.getTxt_alamatsupplier().setText(tableModel.getValueAt(row, 3).toString());
                view.getTxt_notelpsupplier().setText(tableModel.getValueAt(row, 4).toString());
            }
        });
    }

    public void simpanData() {
        supplier s = new supplier();
        s.setId_supplier(view.getTxt_idsupplier().getText());
        s.setNamaSupplier(view.getTxt_namasupplier().getText());
        s.setAlamat(view.getTxt_alamatsupplier().getText());
        s.setNoTelp(view.getTxt_notelpsupplier().getText());

        if (dao.insert(s)) {
            JOptionPane.showMessageDialog(view, "Data supplier tersimpan!");
            tampilData();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(view, "Gagal menyimpan supplier");
        }
    }

    public void updateData() {
        int baris = view.getTbl_supplier().getSelectedRow();
        if (baris != -1) {
            supplier s = new supplier();
            s.setId_supplier(view.getTxt_idsupplier().getText());
            s.setNamaSupplier(view.getTxt_namasupplier().getText());
            s.setAlamat(view.getTxt_alamatsupplier().getText());
            s.setNoTelp(view.getTxt_notelpsupplier().getText());

            if (dao.update(s)) {
                JOptionPane.showMessageDialog(view, "Data supplier terupdate!");
                tampilData();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(view, "Gagal mengupdate supplier");
            }
        } else {
            JOptionPane.showMessageDialog(view, "Pilih baris supplier yang ingin diubah");
        }
    }

    public void hapusData() {
        int baris = view.getTbl_supplier().getSelectedRow();
        if (baris != -1) {
            String id = tableModel.getValueAt(baris, 1).toString();
            if (dao.delete(id)) {
                JOptionPane.showMessageDialog(view, "Data supplier dihapus!");
                tampilData();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(view, "Gagal menghapus supplier");
            }
        } else {
            JOptionPane.showMessageDialog(view, "Pilih baris supplier yang ingin dihapus");
        }
    }

    public void setButtonListener() {
        view.getBtn_simpan_supp().addActionListener(e -> simpanData());
        view.getBtn_ubah_supp().addActionListener(e -> updateData());
        view.getBtn_hapus_supp().addActionListener(e -> hapusData());
    }
}
