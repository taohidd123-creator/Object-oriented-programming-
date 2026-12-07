/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package config;

/**
 *
 * @author Hypernova
 */

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class koneksi {
    private static final Path DB_PATH =
            Paths.get("C:/Users/HYPE AMD/OneDrive/Dokumen/OOP/Apk_Management_KOPDES/database/Management_Kopdes.db")
                 .toAbsolutePath();

    private static final String URL =
            "jdbc:sqlite:" + DB_PATH;

    public static Connection getConnection()
            throws SQLException {

        if (!Files.exists(DB_PATH)) {
            throw new SQLException(
                "Database tidak ditemukan: " + DB_PATH
            );
        }

        Connection conn =
                DriverManager.getConnection(URL);

        try (java.sql.Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON");
        }

        return conn;
    }
}