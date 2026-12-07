/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controller;

import dao.laporanDao;
import View.laporanView;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class laporanController {
    private static final String[] NAMA_BULAN = {
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    };

    private laporanView view;
    private DefaultTableModel tableModel;
    private laporanDao dao;

    // Isi combo periode dalam format "yyyy-MM"; elemen pertama null = "Semua Periode"
    private List<String> daftarPeriode = new ArrayList<>();
    private boolean sedangMengisiCombo = false;

    public laporanController(laporanView v) {
        this.view = v;
        this.dao = new laporanDao();
        initComboBox();
        tampilLaporan();
        setListener();
    }

    private void initComboBox() {
        sedangMengisiCombo = true;
        view.getCmb_jnslaporan().removeAllItems();
        view.getCmb_jnslaporan().addItem("Transaksi");
        view.getCmb_jnslaporan().addItem("Stok Produk");

        muatPeriode();
        sedangMengisiCombo = false;
    }

    // Periode = bulan yang punya data + bulan berjalan
    private void muatPeriode() {
        List<String> bulan = dao.getPeriodeTersedia();

        Calendar now = Calendar.getInstance();
        String sekarang = String.format("%04d-%02d", now.get(Calendar.YEAR), now.get(Calendar.MONTH) + 1);
        if (!bulan.contains(sekarang)) {
            bulan.add(0, sekarang);
        }

        daftarPeriode = new ArrayList<>();
        daftarPeriode.add(null);
        daftarPeriode.addAll(bulan);

        view.getCmb_periodelaporan().removeAllItems();
        for (String p : daftarPeriode) {
            view.getCmb_periodelaporan().addItem(labelPeriode(p));
        }
    }

    private String labelPeriode(String yyyyMM) {
        if (yyyyMM == null) {
            return "Semua Periode";
        }
        int tahun = Integer.parseInt(yyyyMM.substring(0, 4));
        int bln = Integer.parseInt(yyyyMM.substring(5, 7));
        return NAMA_BULAN[bln - 1] + " " + tahun;
    }

    private String periodeTerpilih() {
        int idx = view.getCmb_periodelaporan().getSelectedIndex();
        if (idx < 0 || idx >= daftarPeriode.size()) {
            return null;
        }
        return daftarPeriode.get(idx);
    }

    public void tampilLaporan() {
        if (sedangMengisiCombo) {
            return;
        }

        boolean laporanStok = view.getCmb_jnslaporan().getSelectedIndex() == 1;
        String periode = periodeTerpilih();

        Object[] kolom = laporanStok
                ? new Object[]{"TANGGAL", "PRODUK", "JUMLAH"}
                : new Object[]{"TANGGAL", "ID TRANSAKSI", "TOTAL"};

        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        view.getTbl_laporan().setModel(tableModel);

        List<Object[]> baris = laporanStok
                ? dao.getLaporanStok(periode)
                : dao.getLaporanTransaksi(periode);
        for (Object[] b : baris) {
            tableModel.addRow(b);
        }

        // Judul: "LAPORAN <jenis>" dan "PERIODE <bulan tahun>"
        view.getLbl_jenisLaporan().setText(laporanStok ? "STOK PRODUK" : "TRANSAKSI");
        view.getLbl_periode().setText(labelPeriode(periode).toUpperCase());
    }

    public void cetakLaporan() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(view, "Tidak ada data untuk dicetak");
            return;
        }

        try {
            String judul = "LAPORAN " + view.getLbl_jenisLaporan().getText()
                         + " KOPERASI DESA (KOPDES) - " + view.getLbl_periode().getText();
            boolean selesai = view.getTbl_laporan().print(
                JTable.PrintMode.FIT_WIDTH,
                new MessageFormat(judul),
                new MessageFormat("Halaman {0}")
            );
            if (selesai) {
                JOptionPane.showMessageDialog(view, "Laporan berhasil dicetak!");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(view, "Gagal mencetak laporan: " + e.getMessage());
        }
    }

    public void setListener() {
        view.getCmb_jnslaporan().addActionListener(e -> tampilLaporan());
        view.getCmb_periodelaporan().addActionListener(e -> tampilLaporan());
        view.getBtn_cetak().addActionListener(e -> cetakLaporan());
    }
}
