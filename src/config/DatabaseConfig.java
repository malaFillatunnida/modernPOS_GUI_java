/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 *
 * @author ADVAN
 */

public class DatabaseConfig {
    private static Connection connection;
    
    // Sesuaikan URL, USER, dan PASSWORD dengan setingan database Anda
    private static final String URL = "jdbc:mysql://localhost:3306/modern_pos_db";
    private static final String USER = "root";
    private static final String PASS = ""; 

    public static Connection getConnection() throws SQLException {
        // --- PERBAIKAN UTAMA ---
        // Cek apakah koneksi belum ada ATAU sudah terlanjur ditutup (isClosed)
        if (connection == null || connection.isClosed()) {
            try {
                // Daftarkan driver MySQL
                Class.forName("com.mysql.cj.jdbc.Driver");
                // Buka koneksi baru
                connection = DriverManager.getConnection(URL, USER, PASS);
                System.out.println("Koneksi database (re)connected!");
            } catch (ClassNotFoundException e) {
                System.err.println("Driver MySQL tidak ditemukan!");
                e.printStackTrace();
            }
        }
        return connection;
    }
}
