/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package repositories;

import config.DatabaseConfig;
import models.CartItem;
import models.Product;
import java.sql.*;
import java.util.List;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 *
 * @author ADVAN
 */

public class TransactionRepository {

    // Mencari produk berdasarkan SKU (Untuk Barcode Scanner)
    public Product getProductBySku(String sku) {
        Product p = null;
        String sql = "SELECT * FROM products WHERE sku = ?";
        try {
            Connection conn = DatabaseConfig.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, sku);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                p = new Product();
                p.setId(rs.getInt("id"));
                p.setSku(rs.getString("sku"));
                p.setProductName(rs.getString("product_name"));
                p.setSellingPrice(rs.getDouble("selling_price"));
                p.setStock(rs.getInt("stock"));
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("[ERROR] Gagal cari SKU: " + e.getMessage());
        }
        return p;
    }

    // PROSES CHECKOUT (MENGGUNAKAN TRANSACTION ROLLBACK)
    public boolean saveTransaction(int userId, double subTotal, double tax, double grandTotal, double cash, double change, List<CartItem> cart) {
        Connection conn = null;
        try {
            conn = DatabaseConfig.getConnection();
            
            // 1. MATIKAN AUTO-COMMIT (Mulai Transaksi Pengamanan)
            conn.setAutoCommit(false); 

            // 2. Generate Nomor Invoice (Contoh: INV-20231025-143000)
            String invoiceNumber = "INV-" + new SimpleDateFormat("yyyyMMdd-HHmmss").format(new Date());

            // 3. Simpan ke tabel TRANSACTIONS
            String sqlHeader = "INSERT INTO transactions (invoice_number, user_id, sub_total, tax, grand_total, payment_method, cash_given, change_amount) VALUES (?, ?, ?, ?, ?, 'CASH', ?, ?)";
            PreparedStatement stmtHeader = conn.prepareStatement(sqlHeader, Statement.RETURN_GENERATED_KEYS);
            stmtHeader.setString(1, invoiceNumber);
            stmtHeader.setInt(2, userId);
            stmtHeader.setDouble(3, subTotal);
            stmtHeader.setDouble(4, tax);
            stmtHeader.setDouble(5, grandTotal);
            stmtHeader.setDouble(6, cash);
            stmtHeader.setDouble(7, change);
            stmtHeader.executeUpdate();

            // Ambil ID Transaksi yang baru saja dibuat
            ResultSet rsKeys = stmtHeader.getGeneratedKeys();
            int transactionId = 0;
            if (rsKeys.next()) {
                transactionId = rsKeys.getInt(1);
            }
            rsKeys.close();
            stmtHeader.close();

            // 4. Simpan ke tabel TRANSACTION_DETAILS & Kurangi Stok
            String sqlDetail = "INSERT INTO transaction_details (transaction_id, product_id, qty, price, sub_total) VALUES (?, ?, ?, ?, ?)";
            String sqlUpdateStock = "UPDATE products SET stock = stock - ? WHERE id = ?";
            
            PreparedStatement stmtDetail = conn.prepareStatement(sqlDetail);
            PreparedStatement stmtStock = conn.prepareStatement(sqlUpdateStock);

            for (CartItem item : cart) {
                // Insert Detail
                stmtDetail.setInt(1, transactionId);
                stmtDetail.setInt(2, item.getProductId());
                stmtDetail.setInt(3, item.getQty());
                stmtDetail.setDouble(4, item.getPrice());
                stmtDetail.setDouble(5, item.getSubTotal());
                stmtDetail.addBatch(); // Gunakan Batch agar query lebih cepat

                // Update Stock
                stmtStock.setInt(1, item.getQty());
                stmtStock.setInt(2, item.getProductId());
                stmtStock.addBatch();
            }

            stmtDetail.executeBatch();
            stmtStock.executeBatch();

            stmtDetail.close();
            stmtStock.close();

            // 5. JIKA SEMUA SUKSES, COMMIT! (Simpan permanen)
            conn.commit();
            return true;

        } catch (SQLException e) {
            // JIKA ADA ERROR, ROLLBACK! (Batalkan semua)
            System.err.println("[CRITICAL ERROR] Transaksi Gagal, melakukan Rollback: " + e.getMessage());
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            return false;
        } finally {
            // 6. Kembalikan state Auto-Commit seperti semula
            try {
                if (conn != null) conn.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}