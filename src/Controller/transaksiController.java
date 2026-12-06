/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controller;

import model.produk;
import model.transaksi;
import dao.produkDao;
import dao.transaksiDao;
import View.transaksiView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class transaksiController {
    private transaksiView view;
    private DefaultTableModel tableModel;
    private transaksiDao dao;
    private produkDao prodDao;
    private List<produk> daftarProduk;
    private SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

    public transaksiController(transaksiView v) {
        this.view = v;
        this.dao = new transaksiDao();
        this.prodDao = new produkDao();
        initTableModel();
        loadComboProduk();
        clearForm();
        setButtonListener();
    }

    private void initTableModel() {
        tableModel = new DefaultTableModel(
            new Object[]{"NO", "Produk", "Jumlah", "Harga", "Subtotal"}, 0
        );
        view.getTabel_Transaksi().setModel(tableModel);
    }

    public void loadComboProduk() {
        view.getCmb_produk().removeAllItems();
        daftarProduk = prodDao.getAllProduk();
        for (produk p : daftarProduk) {
            view.getCmb_produk().addItem(p.getIdProduk() + " - " + p.getNamaProduk());
        }
    }

    public void clearForm() {
        view.getTxt_idTransaksi().setText("");
        view.getDate_tanggal().setDate(new Date());
        view.getTxt_idAnggota().setText("");
        view.getTxt_jumlah().setText("");
        tableModel.setRowCount(0);
        view.getLbl_total().setText("Rp 0");
    }

    public void tambahItem() {
        int idx = view.getCmb_produk().getSelectedIndex();
        if (idx == -1 || view.getTxt_jumlah().getText().isEmpty()) {
            JOptionPane.showMessageDialog(view, "Pilih produk dan isi jumlah terlebih dahulu!");
            return;
        }

        produk p = daftarProduk.get(idx);
        int jumlah = Integer.parseInt(view.getTxt_jumlah().getText());
        double harga = p.getHarga();
        double subtotal = harga * jumlah;
        int no = tableModel.getRowCount() + 1;

        tableModel.addRow(new Object[]{
            no,
            p.getNamaProduk(),
            jumlah,
            harga,
            subtotal
        });

        view.getTxt_jumlah().setText("");
        hitungTotal();
    }

    public void hitungTotal() {
        double total = 0;
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            total += Double.parseDouble(tableModel.getValueAt(i, 4).toString());
        }
        view.getLbl_total().setText("Rp " + String.format("%.0f", total));
    }

    public void simpanTransaksi() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(view, "Daftar transaksi masih kosong!");
            return;
        }

        transaksi t = new transaksi();
        t.setIdTransaksi(view.getTxt_idTransaksi().getText());
        t.setTanggal(sdf.format(view.getDate_tanggal().getDate()));
        t.setIdAnggota(view.getTxt_idAnggota().getText());

        double total = 0;
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            total += Double.parseDouble(tableModel.getValueAt(i, 4).toString());
        }
        t.setTotal(total);

        if (dao.insert(t)) {
            JOptionPane.showMessageDialog(view, "Transaksi berhasil disimpan!");
            clearForm();
        } else {
            JOptionPane.showMessageDialog(view, "Gagal menyimpan transaksi");
        }
    }

    public void setButtonListener() {
        view.getBtn_tambah().addActionListener(e -> tambahItem());
        view.getBtn_simpanTransaksi().addActionListener(e -> simpanTransaksi());
    }
}
