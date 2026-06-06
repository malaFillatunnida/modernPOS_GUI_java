/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package repositories;

import config.DatabaseConfig;
import models.TransactionHistory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author ADVAN
 */

public class ReportRepository {

    public List<TransactionHistory> getAllTransactions() {
        List<TransactionHistory> list = new ArrayList<>();
        // Mengambil transaksi terbaru di paling atas
        String sql = "SELECT invoice_number, created_at, sub_total, tax, grand_total FROM transactions ORDER BY created_at DESC";
        
        try {
            Connection conn = DatabaseConfig.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                list.add(new TransactionHistory(
                    rs.getString("invoice_number"),
                    rs.getString("created_at"), // Format timestamp default dari MySQL
                    rs.getDouble("sub_total"),
                    rs.getDouble("tax"),
                    rs.getDouble("grand_total")
                ));
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("[ERROR] Gagal mengambil data laporan: " + e.getMessage());
        }
        return list;
    }
}