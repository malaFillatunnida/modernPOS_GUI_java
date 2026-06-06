/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package repositories;

import config.DatabaseConfig;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
/**
 *
 * @author ADVAN
 */


public class DashboardRepository {

    public int getTotalProducts() {
        int total = 0;
        try {
            Connection conn = DatabaseConfig.getConnection();
            String sql = "SELECT COUNT(*) AS total FROM products";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                total = rs.getInt("total");
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("[ERROR] Gagal mengambil total produk: " + e.getMessage());
        }
        return total;
    }

    public double getTodayIncome() {
        double income = 0.0;
        try {
            Connection conn = DatabaseConfig.getConnection();
            // Menghitung total pendapatan hari ini. IFNULL digunakan agar tidak error jika belum ada transaksi.
            String sql = "SELECT IFNULL(SUM(grand_total), 0) AS income FROM transactions WHERE DATE(created_at) = CURDATE()";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                income = rs.getDouble("income");
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("[ERROR] Gagal mengambil pendapatan hari ini: " + e.getMessage());
        }
        return income;
    }
}