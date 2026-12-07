/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controller;

import model.detailTransaksi;
import model.produk;
import model.transaksi;
import dao.anggotaDao;
import dao.produkDao;
import dao.transaksiDao;
import View.transaksiView;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class transaksiController {
    private transaksiView view;
    private DefaultTableModel tableModel;
    private transaksiDao dao;
    private produkDao prodDao;
    private anggotaDao angDao;

    // Produk yang ada di combo box (urutan sama dengan combo)
    private List<produk> daftarProduk = new ArrayList<>();

    // Keranjang: keranjang.get(i) dan namaKeranjang.get(i) = baris ke-i di tabel
    private List<detailTransaksi> keranjang = new ArrayList<>();
    private List<String> namaKeranjang = new ArrayList<>();

    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));

    public transaksiController(transaksiView v) {
        this.view = v;
        this.dao = new transaksiDao();
        this.prodDao = new produkDao();
        this.angDao = new anggotaDao();
        initTableModel();
        loadComboProduk();
        view.getTxt_tanggal().setDate(new Date());
        hitungTotal();
        setButtonListener();
    }

    private void initTableModel() {
        tableModel = new DefaultTableModel(
            new Object[]{"NO", "Produk", "Jumlah", "Harga", "Subtotal"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        view.getTbl_transaksi().setModel(tableModel);
    }

    public void loadComboProduk() {
        view.getCmb_produk().removeAllItems();
        daftarProduk = prodDao.getAll();
        for (produk p : daftarProduk) {
            view.getCmb_produk().addItem(p.getNamaProduk());
        }
    }

    // Jumlah produk tertentu yang sudah ada di keranjang
    private int jumlahDiKeranjang(int idProduk) {
        int total = 0;
        for (detailTransaksi d : keranjang) {
            if (d.getId_produk() == idProduk) {
                total += d.getJumlah();
            }
        }
        return total;
    }

    public void tambahKeKeranjang() {
        int idx = view.getCmb_produk().getSelectedIndex();
        if (idx < 0 || idx >= daftarProduk.size()) {
            JOptionPane.showMessageDialog(view, "Pilih produk terlebih dahulu");
            return;
        }

        int jumlah;
        try {
            jumlah = Integer.parseInt(view.getTxt_jumlah().getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(view, "Jumlah harus berupa angka bulat");
            return;
        }
        if (jumlah <= 0) {
            JOptionPane.showMessageDialog(view, "Jumlah harus lebih dari 0");
            return;
        }

        produk p = daftarProduk.get(idx);

        // Ambil stok terbaru dari database, lalu kurangi yang sudah ada di keranjang
        int tersedia = prodDao.getStokTersedia(p.getId_produk()) - jumlahDiKeranjang(p.getId_produk());
        if (jumlah > tersedia) {
            JOptionPane.showMessageDialog(view,
                "Stok " + p.getNamaProduk() + " tidak cukup. Tersedia: " + Math.max(tersedia, 0));
            return;
        }

        // Produk yang sama digabung jadi satu baris
        boolean sudahAda = false;
        for (int i = 0; i < keranjang.size(); i++) {
            detailTransaksi d = keranjang.get(i);
            if (d.getId_produk() == p.getId_produk()) {
                d.setJumlah(d.getJumlah() + jumlah);
                d.setSubtotal(d.getHarga().multiply(BigDecimal.valueOf(d.getJumlah())));
                sudahAda = true;
                break;
            }
        }
        if (!sudahAda) {
            detailTransaksi d = new detailTransaksi();
            d.setId_produk(p.getId_produk());
            d.setJumlah(jumlah);
            d.setHarga(p.getHargaProduk());
            d.setSubtotal(p.getHargaProduk().multiply(BigDecimal.valueOf(jumlah)));
            keranjang.add(d);
            namaKeranjang.add(p.getNamaProduk());
        }

        view.getTxt_jumlah().setText("");
        tampilKeranjang();
    }

    private void tampilKeranjang() {
        tableModel.setRowCount(0);
        for (int i = 0; i < keranjang.size(); i++) {
            detailTransaksi d = keranjang.get(i);
            tableModel.addRow(new Object[]{
                i + 1,
                namaKeranjang.get(i),
                d.getJumlah(),
                d.getHarga(),
                d.getSubtotal()
            });
        }
        hitungTotal();
    }

    private BigDecimal totalKeranjang() {
        BigDecimal total = BigDecimal.ZERO;
        for (detailTransaksi d : keranjang) {
            total = total.add(d.getSubtotal());
        }
        return total;
    }

    private void hitungTotal() {
        view.getTxtTotal().setText(rupiah.format(totalKeranjang()));
    }

    public void hapusDariKeranjang() {
        int baris = view.getTbl_transaksi().getSelectedRow();
        if (baris == -1 || baris >= keranjang.size()) {
            return;
        }
        keranjang.remove(baris);
        namaKeranjang.remove(baris);
        tampilKeranjang();
    }

    public void clearForm() {
        view.getTxt_idtransaksi().setText("");
        view.getTxt_idanggota().setText("");
        view.getTxt_jumlah().setText("");
        view.getTxt_tanggal().setDate(new Date());
        keranjang.clear();
        namaKeranjang.clear();
        tampilKeranjang();
        loadComboProduk();
    }

    public void simpanTransaksi() {
        String idAnggota = view.getTxt_idanggota().getText().trim();
        String idTrx = view.getTxt_idtransaksi().getText().trim();
        Date tanggal = view.getTxt_tanggal().getDate();

        if (keranjang.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Keranjang masih kosong. Tambahkan produk dulu");
            return;
        }
        if (idAnggota.isEmpty()) {
            JOptionPane.showMessageDialog(view, "ID anggota tidak boleh kosong");
            return;
        }
        if (angDao.getById(idAnggota) == null) {
            JOptionPane.showMessageDialog(view, "ID anggota tidak ditemukan");
            return;
        }
        if (tanggal == null) {
            JOptionPane.showMessageDialog(view, "Tanggal harus diisi");
            return;
        }

        // ID transaksi kosong = otomatis
        int id;
        if (idTrx.isEmpty()) {
            id = dao.nextId();
        } else {
            try {
                id = Integer.parseInt(idTrx);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(view, "ID transaksi harus berupa angka");
                return;
            }
            if (dao.exists(id)) {
                JOptionPane.showMessageDialog(view, "ID transaksi sudah dipakai");
                return;
            }
        }

        transaksi t = new transaksi();
        t.setId_transaksi(id);
        t.setId_anggota(idAnggota);
        t.setTanggal(tanggal);
        t.setTotal(totalKeranjang());

        if (dao.insertTransaksi(t, keranjang)) {
            JOptionPane.showMessageDialog(view,
                "Transaksi #" + id + " tersimpan!\nTotal: " + rupiah.format(t.getTotal()));
            clearForm();
        } else {
            JOptionPane.showMessageDialog(view, "Gagal menyimpan transaksi");
        }
    }

    public void setButtonListener() {
        view.getBtn_tambah().addActionListener(e -> tambahKeKeranjang());
        view.getBtn_simpantransaksi().addActionListener(e -> simpanTransaksi());

        // Tekan Delete pada baris terpilih untuk membuang item dari keranjang
        view.getTbl_transaksi().addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent e) {
                if (e.getKeyCode() == java.awt.event.KeyEvent.VK_DELETE) {
                    hapusDariKeranjang();
                }
            }
        });
    }
}
