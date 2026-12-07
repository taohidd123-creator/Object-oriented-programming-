/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controller;

import model.stok;
import dao.stokDao;
import View.stokView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class stokController {
    private stokView view;
    private DefaultTableModel tableModel;
    private stokDao dao;
    private SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

    public stokController(stokView v) {
        this.view = v;
        this.dao = new stokDao();
        initTableModel();
        tampilData();
        setTableClick();
        setButtonListener();
    }

    private void initTableModel() {
        tableModel = new DefaultTableModel(
            new Object[]{"NO", "ID Produk", "Jumlah", "Tanggal"}, 0
        );
        view.getTabel_Stok().setModel(tableModel);
    }

    public void clearForm() {
        view.getTxt_idProduk().setText("");
        view.getTxt_jumlahStok().setText("");
        view.getDate_tanggal().setDate(new Date());
        view.getTabel_Stok().clearSelection();
    }

    public void tampilData() {
        List<stok> list = dao.getAllStok();
        tableModel.setRowCount(0);
        int no = 1;
        for (stok s : list) {
            Object[] row = {
                no++,
                s.getIdProduk(),
                s.getJumlah(),
                s.getTanggal()
            };
            tableModel.addRow(row);
        }
    }

    public void setTableClick() {
        view.getTabel_Stok().getSelectionModel().addListSelectionListener(e -> {
            int row = view.getTabel_Stok().getSelectedRow();
            if (row != -1) {
                view.getTxt_idProduk().setText(tableModel.getValueAt(row, 1).toString());
                view.getTxt_jumlahStok().setText(tableModel.getValueAt(row, 2).toString());
                try {
                    Date tgl = sdf.parse(tableModel.getValueAt(row, 3).toString());
                    view.getDate_tanggal().setDate(tgl);
                } catch (Exception ex) {
                    view.getDate_tanggal().setDate(null);
                }
            }
        });
    }

    public void simpanData() {
        stok s = new stok();
        s.setIdProduk(view.getTxt_idProduk().getText());
        s.setJumlah(Integer.parseInt(view.getTxt_jumlahStok().getText()));
        s.setTanggal(sdf.format(view.getDate_tanggal().getDate()));

        if (dao.insert(s)) {
            JOptionPane.showMessageDialog(view, "Data stok tersimpan!");
            tampilData();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(view, "Gagal menyimpan stok");
        }
    }

    public void updateData() {
        int baris = view.getTabel_Stok().getSelectedRow();
        if (baris != -1) {
            stok s = new stok();
            s.setIdProduk(view.getTxt_idProduk().getText());
            s.setJumlah(Integer.parseInt(view.getTxt_jumlahStok().getText()));
            s.setTanggal(sdf.format(view.getDate_tanggal().getDate()));

            if (dao.update(s)) {
                JOptionPane.showMessageDialog(view, "Data stok terupdate!");
                tampilData();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(view, "Gagal mengupdate stok");
            }
        } else {
            JOptionPane.showMessageDialog(view, "Pilih baris data stok yang ingin diubah");
        }
    }

    public void setButtonListener() {
        view.getBtn_simpan().addActionListener(e -> simpanData());
        view.getBtn_ubah().addActionListener(e -> updateData());
    }
}
