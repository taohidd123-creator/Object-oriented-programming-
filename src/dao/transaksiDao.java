/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package dao;

import config.koneksi;
import model.transaksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class transaksiDao {


public int getJumlahTransaksi() {
    int jumlah = 0;

    String sql = "SELECT COUNT(*) FROM transaksi";

    try {
        PreparedStatement ps = koneksi.getConnection().prepareStatement(sql);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            jumlah = rs.getInt(1);
        }

    } catch (Exception e) {
        System.out.println(e.getMessage());
    }

    return jumlah;
}
}
