/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controller;

import model.transaksi;
import dao.transaksiDao;
import View.laporanView;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class laporanController {
    private laporanView view;
    private DefaultTableModel tableModel;
    private transaksiDao dao;

    public laporanController(laporanView v) {
        this.view = v;
        this.dao = new transaksiDao();
        initComboBox();
        initTableModel();
        tampilLaporan();
        setListener();
    }

    private void initComboBox() {
        view.getCmb_jenisLaporan().removeAllItems();
        view.getCmb_jenisLaporan().addItem("Laporan Transaksi");
        view.getCmb_jenisLaporan().addItem("Laporan Stok Produk");

        view.getCmb_periode().removeAllItems();
        view.getCmb_periode().addItem("Semua Periode");
        view.getCmb_periode().addItem("Bulan Ini");
    }

    private void initTableModel() {
        tableModel = new DefaultTableModel(
            new Object[]{"TANGGAL", "ID TRANSAKSI", "TOTAL"}, 0
        );
        view.getTabel_Laporan().setModel(tableModel);
    }

    public void tampilLaporan() {
        List<transaksi> list = dao.getAllTransaksi();
        tableModel.setRowCount(0);
        for (transaksi t : list) {
            tableModel.addRow(new Object[]{
                t.getTanggal(),
                t.getIdTransaksi(),
                t.getTotal()
            });
        }
    }

    public void cetakLaporan() {
        try {
            boolean selesai = view.getTabel_Laporan().print(
                JTable.PrintMode.FIT_WIDTH,
                new java.text.MessageFormat("LAPORAN KOPERASI DESA (KOPDES)"),
                null
            );
            if (selesai) {
                JOptionPane.showMessageDialog(view, "Laporan berhasil dicetak!");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(view, "Gagal mencetak laporan: " + e.getMessage());
        }
    }

    public void setListener() {
        view.getCmb_jenisLaporan().addActionListener(e -> tampilLaporan());
        view.getCmb_periode().addActionListener(e -> tampilLaporan());
        view.getBtn_cetak().addActionListener(e -> cetakLaporan());
    }
}
