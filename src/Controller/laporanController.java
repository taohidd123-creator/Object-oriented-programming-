/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controller;

import dao.laporanDao;
import dao.produkDao;
import model.produk;
import View.laporanView;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
import net.sf.jasperreports.view.JasperViewer;

/**
 * Semua laporan memakai SATU template: /report/laporan.jrxml.
 * Cara menambah laporan baru:
 *   1. tambahkan nama jenisnya di JENIS_LAPORAN,
 *   2. tambahkan satu "case" di isiTabel() yang mengisi tabel (maksimal 5 kolom).
 * Judul, nama kolom, dan isi laporan otomatis mengikuti tabel yang tampil di layar.
 */
public class laporanController {
    private static final String[] NAMA_BULAN = {
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    };

    // Nama jenis laporan di combo box (judul = "LAPORAN " + nama ini)
    private static final String[] JENIS_LAPORAN = {"Transaksi", "Stok Produk", "Produk"};
    private static final int TRANSAKSI = 0, STOK = 1, PRODUK = 2;

    private static final int MAKS_KOLOM = 5;

    private laporanView view;
    private DefaultTableModel tableModel;
    private laporanDao dao;
    private produkDao prodDao;
    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));

    // Isi combo periode dalam format "yyyy-MM"; elemen pertama null = "Semua Periode"
    private List<String> daftarPeriode = new ArrayList<>();

    public laporanController(laporanView v) {
        this.view = v;
        this.dao = new laporanDao();
        this.prodDao = new produkDao();
        initComboBox();
        tampilLaporan();
        setListener();
    }

    private void initComboBox() {
        view.getCmb_jnslaporan().removeAllItems();
        for (String j : JENIS_LAPORAN) {
            view.getCmb_jnslaporan().addItem(j);
        }
        muatPeriode();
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

    private int jenisTerpilih() {
        int idx = view.getCmb_jnslaporan().getSelectedIndex();
        return idx < 0 ? TRANSAKSI : idx;
    }

    // Laporan yang tidak menurut periode (daftar produk)
    private boolean pakaiPeriode(int jenis) {
        return jenis != PRODUK;
    }

    public void tampilLaporan() {
        int jenis = jenisTerpilih();
        String periode = pakaiPeriode(jenis) ? periodeTerpilih() : null;

        isiTabel(jenis, periode);

        // Judul di layar: "LAPORAN <jenis>" dan "PERIODE <bulan tahun>"
        view.getLbl_jenisLaporan().setText(JENIS_LAPORAN[jenis].toUpperCase());
        view.getLbl_periode().setText(pakaiPeriode(jenis) ? labelPeriode(periode).toUpperCase() : "SEMUA DATA");
    }

    // Mengisi tabel sesuai jenis laporan. Tambah laporan baru = tambah satu case di sini.
    private void isiTabel(int jenis, String periode) {
        Object[] kolom;
        List<Object[]> baris;

        switch (jenis) {
            case STOK:
                kolom = new Object[]{"TANGGAL", "PRODUK", "JUMLAH"};
                baris = dao.getLaporanStok(periode);
                break;
            case PRODUK:
                kolom = new Object[]{"ID PRODUK", "NAMA PRODUK", "KATEGORI", "HARGA", "STOK"};
                baris = new ArrayList<>();
                for (produk p : prodDao.getAll()) {
                    baris.add(new Object[]{
                        p.getId_produk(), p.getNamaProduk(), p.getNamaKategori(),
                        p.getHargaProduk(), p.getStok()
                    });
                }
                break;
            default:
                kolom = new Object[]{"TANGGAL", "ID TRANSAKSI", "TOTAL"};
                baris = dao.getLaporanTransaksi(periode);
                break;
        }

        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        view.getTbl_laporan().setModel(tableModel);
        for (Object[] b : baris) {
            tableModel.addRow(b);
        }
    }

    // Nilai sel untuk dicetak: kolom uang diformat Rupiah
    private String teks(int jenis, int kolom, Object nilai) {
        if (nilai == null) {
            return "";
        }
        boolean kolomUang = (jenis == TRANSAKSI && kolom == 2) || (jenis == PRODUK && kolom == 3);
        if (kolomUang && nilai instanceof Number) {
            return rupiah.format(new BigDecimal(nilai.toString()));
        }
        return nilai.toString();
    }

    // Ringkasan di akhir laporan (kosong = tidak dicetak)
    private String ringkasan(int jenis) {
        int n = tableModel.getRowCount();
        if (jenis == TRANSAKSI) {
            BigDecimal total = BigDecimal.ZERO;
            for (int i = 0; i < n; i++) {
                Object v = tableModel.getValueAt(i, 2);
                if (v instanceof Number) {
                    total = total.add(new BigDecimal(v.toString()));
                }
            }
            return "TOTAL KESELURUHAN : " + rupiah.format(total);
        }
        if (jenis == STOK) {
            long total = 0;
            for (int i = 0; i < n; i++) {
                Object v = tableModel.getValueAt(i, 2);
                if (v instanceof Number) {
                    total += ((Number) v).longValue();
                }
            }
            return "TOTAL JUMLAH : " + total;
        }
        return "JUMLAH PRODUK : " + n;
    }

    // Membuka laporan (preview Jasper; dari sana bisa dicetak / disimpan PDF)
    public void cetakLaporan() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(view, "Tidak ada data untuk dicetak");
            return;
        }

        int jenis = jenisTerpilih();
        int jumlahKolom = Math.min(tableModel.getColumnCount(), MAKS_KOLOM);

        // Parameter: judul, periode, ringkasan, dan nama kolom (H1..H5)
        Map<String, Object> parameter = new HashMap<>();
        parameter.put("JUDUL", "LAPORAN " + JENIS_LAPORAN[jenis].toUpperCase());
        parameter.put("PERIODE_LABEL", pakaiPeriode(jenis) ? labelPeriode(periodeTerpilih()) : "");
        parameter.put("RINGKASAN", ringkasan(jenis));
        for (int k = 0; k < MAKS_KOLOM; k++) {
            parameter.put("H" + (k + 1), k < jumlahKolom ? tableModel.getColumnName(k) : "");
        }

        // Data: isi tabel yang sedang tampil, field c1..c5
        Collection<Map<String, ?>> data = new ArrayList<>();
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            Map<String, Object> baris = new HashMap<>();
            for (int k = 0; k < jumlahKolom; k++) {
                baris.put("c" + (k + 1), teks(jenis, k, tableModel.getValueAt(i, k)));
            }
            data.add(baris);
        }

        try (InputStream in = getClass().getResourceAsStream("/report/laporan.jrxml")) {
            if (in == null) {
                JOptionPane.showMessageDialog(view, "File laporan tidak ditemukan: /report/laporan.jrxml");
                return;
            }

            // .jrxml dikompilasi saat dicetak, jadi tidak perlu file .jasper
            JasperReport report = JasperCompileManager.compileReport(in);
            JasperPrint print = JasperFillManager.fillReport(report, parameter, new JRMapCollectionDataSource(data));
            JasperViewer.viewReport(print, false);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(view, "Gagal membuat laporan: " + e.getMessage());
        }
    }

    public void setListener() {
        view.getCmb_jnslaporan().addActionListener(e -> tampilLaporan());
        view.getCmb_periodelaporan().addActionListener(e -> tampilLaporan());
        view.getBtn_cetak().addActionListener(e -> cetakLaporan());
    }
}
