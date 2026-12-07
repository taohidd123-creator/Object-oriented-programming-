/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controller;

import model.stok;
import dao.stokDao;
import dao.produkDao;
import model.produk;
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

    // Daftar produk, urutannya sama dengan isi combo box nama produk
    private List<produk> daftarProduk = new ArrayList<>();

    public stokController(stokView v) {
        this.view = v;
        this.dao = new stokDao();
        initTableModel();
        loadComboProduk();
        tampilData();
        setTableClick();
        setButtonListener();
    }

    private void initTableModel() {
        tableModel = new DefaultTableModel(
            new Object[]{"NO", "Nama Produk", "Jumlah", "Tanggal"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        view.getTbl_stok().setModel(tableModel);
    }

    private void loadComboProduk() {
        view.getCmb_produk().removeAllItems();
        daftarProduk = new produkDao().getAll();
        for (produk p : daftarProduk) {
            view.getCmb_produk().addItem(p.getNamaProduk());
        }
    }

    // Mencari index produk di combo berdasarkan ID (-1 bila tidak ada)
    private int indexProduk(int idProduk) {
        for (int i = 0; i < daftarProduk.size(); i++) {
            if (daftarProduk.get(i).getId_produk() == idProduk) return i;
        }
        return -1;
    }

    private String namaProduk(int idProduk) {
        int i = indexProduk(idProduk);
        return i < 0 ? String.valueOf(idProduk) : daftarProduk.get(i).getNamaProduk();
    }

    public void clearForm() {
        if (view.getCmb_produk().getItemCount() > 0) {
            view.getCmb_produk().setSelectedIndex(0);
        }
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
                namaProduk(s.getId_produk()),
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
                view.getCmb_produk().setSelectedIndex(indexProduk(s.getId_produk()));
                view.getTxt_jumlahstok().setText(String.valueOf(s.getJumlahStok()));
                view.getTxt_tanggalStok().setDate(s.getTanggal());
            }
        });
    }

    // Membaca & memvalidasi form. Mengembalikan null bila ada yang salah.
    private stok bacaForm() {
        int idx = view.getCmb_produk().getSelectedIndex();
        String jumlah = view.getTxt_jumlahstok().getText().trim();
        Date tanggal = view.getTxt_tanggalStok().getDate();

        if (idx < 0 || idx >= daftarProduk.size() || jumlah.isEmpty() || tanggal == null) {
            JOptionPane.showMessageDialog(view, "Produk, jumlah stok, dan tanggal harus diisi");
            return null;
        }

        stok s = new stok();
        try {
            s.setId_produk(daftarProduk.get(idx).getId_produk());
            s.setJumlahStok(Integer.parseInt(jumlah));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(view, "Jumlah stok harus berupa angka");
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
            JOptionPane.showMessageDialog(view, "Gagal menyimpan stok");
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
            JOptionPane.showMessageDialog(view, "Gagal mengupdate stok");
        }
    }

    public void setButtonListener() {
        view.getBtn_simpan_stok().addActionListener(e -> simpanData());
        view.getBtn_ubah_stok().addActionListener(e -> updateData());
    }
}
