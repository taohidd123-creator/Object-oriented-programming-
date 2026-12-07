/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controller;

import View.*;
import java.awt.BorderLayout;
import java.awt.Component;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import dao.produkDao;
import dao.anggotaDao;
import dao.transaksiDao;
import model.transaksi;

public class mainController {
    private final mainView view;
    private final JPanel panelUtama;
    private final JPanel dashboardPanel;

    public mainController(mainView view, JPanel panelUtama) {
        this.view = view;
        this.panelUtama = panelUtama;

        // Membungkus tampilan awal jPanel2 beserta koordinat posisinya (bounds)
        this.dashboardPanel = new JPanel(null);
        this.dashboardPanel.setBackground(panelUtama.getBackground());
        for (Component comp : panelUtama.getComponents()) {
            this.dashboardPanel.add(comp);
        }

        // Ubah panelUtama menjadi BorderLayout dan tampilkan dashboardPanel
        gantiHalaman(this.dashboardPanel);
    }

    private void gantiHalaman(JPanel halamanBaru) {
        if (panelUtama == null || halamanBaru == null) {
        return;
    }
        
        panelUtama.removeAll();
        panelUtama.setLayout(new BorderLayout());
        panelUtama.add(halamanBaru, BorderLayout.CENTER);
        panelUtama.revalidate();
        panelUtama.repaint();
        updateDashboard();
    }

    public void tampilDashboard() {
         updateDashboard();
        gantiHalaman(dashboardPanel);
    }

    public void tampilProduk() {
        gantiHalaman(new produkView());
    }

    public void tampilKategori() {
        gantiHalaman(new kategoriView());
    }

    public void tampilStok() {
        gantiHalaman(new stokView());
    }

    public void tampilSupplier() {
        gantiHalaman(new supplierView());
    }

    public void tampilAnggota() {
        gantiHalaman(new anggotaView());
    }

    public void tampilPetugas() {
        gantiHalaman(new petugasView());
    }

    public void tampilTransaksi() {
        gantiHalaman(new transaksiView());
    }

    public void tampilLaporan() {
        gantiHalaman(new laporanView());
    }

    public void keluarAplikasi() {
        int konfirmasi = JOptionPane.showConfirmDialog(
            view,
            "Apakah Anda yakin ingin keluar?",
            "Konfirmasi Keluar",
            JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi == JOptionPane.YES_OPTION) {
            new loginView().setVisible(true);
            view.dispose();
        }
    }
    private void updateDashboard() {
        
    produkDao daoP = new produkDao();
    anggotaDao daoA = new anggotaDao();
    transaksiDao daoT = new transaksiDao();
    int produk = daoP.getJumlahProduk();
    int anggota = daoA.getJumlahAnggota();
    int transaksi = daoT.getJumlahTransaksi();

    view.getLbl_jumlahProduk().setText(String.valueOf(produk));
    view.getLbl_jumlahAnggota().setText(String.valueOf(anggota));
    view.getLbl_jumlahTransaksi().setText(String.valueOf(transaksi));
}
}