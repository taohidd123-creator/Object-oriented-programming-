/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controller;

import model.stok;
import dao.stokDao;
import View.stokView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class stokController {
    private stokView view;
    private DefaultTableModel tableModel;
    private stokDao dao;
    private SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

    // Data stok, urutannya sama dengan baris tabel (tabel tidak menampilkan id_stok,
    // tapi id_stok dibutuhkan untuk tombol Ubah)
    private List<stok> data = new ArrayList<>();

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
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        view.getTbl_stok().setModel(tableModel);
    }

    public void clearForm() {
        view.getTxt_idproduk().setText("");
        view.getTxt_jumlahstok().setText("");
        view.getTxt_tanggalStok().setDate(new Date());
        view.getTbl_stok().clearSelection();
    }

    public void tampilData() {
        data = dao.getAll();
        tableModel.setRowCount(0);
        int no = 1;
        for (stok s : data) {
            Object[] row = {
                no++,
                s.getId_produk(),
                s.getJumlahStok(),
                s.getTanggal() == null ? "" : sdf.format(s.getTanggal())
            };
            tableModel.addRow(row);
        }
    }

    public void setTableClick() {
        view.getTbl_stok().getSelectionModel().addListSelectionListener(e -> {
            int row = view.getTbl_stok().getSelectedRow();
            if (row != -1 && row < data.size()) {
                stok s = data.get(row);
                view.getTxt_idproduk().setText(String.valueOf(s.getId_produk()));
                view.getTxt_jumlahstok().setText(String.valueOf(s.getJumlahStok()));
                view.getTxt_tanggalStok().setDate(s.getTanggal());
            }
        });
    }

    // Membaca & memvalidasi form. Mengembalikan null bila ada yang salah.
    private stok bacaForm() {
        String idProduk = view.getTxt_idproduk().getText().trim();
        String jumlah = view.getTxt_jumlahstok().getText().trim();
        Date tanggal = view.getTxt_tanggalStok().getDate();

        if (idProduk.isEmpty() || jumlah.isEmpty() || tanggal == null) {
            JOptionPane.showMessageDialog(view, "ID produk, jumlah stok, dan tanggal harus diisi");
            return null;
        }

        stok s = new stok();
        try {
            s.setId_produk(Integer.parseInt(idProduk));
            s.setJumlahStok(Integer.parseInt(jumlah));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(view, "ID produk dan jumlah stok harus berupa angka");
            return null;
        }
        s.setTanggal(tanggal);
        return s;
    }

    public void simpanData() {
        stok s = bacaForm();
        if (s == null) return;

        if (dao.insert(s)) {
            JOptionPane.showMessageDialog(view, "Data stok tersimpan!");
            tampilData();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(view, "Gagal menyimpan stok (ID produk tidak ditemukan?)");
        }
    }

    public void updateData() {
        int baris = view.getTbl_stok().getSelectedRow();
        if (baris == -1 || baris >= data.size()) {
            JOptionPane.showMessageDialog(view, "Pilih baris data stok yang ingin diubah");
            return;
        }

        stok s = bacaForm();
        if (s == null) return;
        s.setId_stok(data.get(baris).getId_stok());

        if (dao.update(s)) {
            JOptionPane.showMessageDialog(view, "Data stok terupdate!");
            tampilData();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(view, "Gagal mengupdate stok (ID produk tidak ditemukan?)");
        }
    }

    public void setButtonListener() {
        view.getBtn_simpan_stok().addActionListener(e -> simpanData());
        view.getBtn_ubah_stok().addActionListener(e -> updateData());
    }
}
