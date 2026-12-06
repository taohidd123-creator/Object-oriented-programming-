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
      
    }
}

