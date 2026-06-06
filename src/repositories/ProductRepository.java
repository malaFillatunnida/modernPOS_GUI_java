/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package repositories;

import config.DatabaseConfig;
import models.Category;
import models.Product;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author ADVAN
 */

public class ProductRepository {

    // Ambil semua data produk digabung (JOIN) dengan nama kategorinya
    public List<Product> getAllProducts() {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT p.*, c.category_name FROM products p " +
                     "JOIN categories c ON p.category_id = c.id ORDER BY p.id DESC";
        
        try {
            Connection conn = DatabaseConfig.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Product p = new Product();
                p.setId(rs.getInt("id"));
                p.setCategoryId(rs.getInt("category_id"));
                p.setCategoryName(rs.getString("category_name"));
                p.setSku(rs.getString("sku"));
                p.setProductName(rs.getString("product_name"));
                p.setPurchasePrice(rs.getDouble("purchase_price"));
                p.setSellingPrice(rs.getDouble("selling_price"));
                p.setStock(rs.getInt("stock"));
                p.setMinStock(rs.getInt("min_stock"));
                list.add(p);
            }
            // Hanya tutup statement dan result set
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("[ERROR] Gagal mengambil data produk: " + e.getMessage());
        }
        return list;
    }

    // Ambil list kategori untuk ditampung di JComboBox Form Input
    public List<Category> getAllCategories() {
        List<Category> list = new ArrayList<>();
        String sql = "SELECT id, category_name FROM categories ORDER BY category_name ASC";
        
        try {
            Connection conn = DatabaseConfig.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                list.add(new Category(rs.getInt("id"), rs.getString("category_name")));
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("[ERROR] Gagal mengambil kategori: " + e.getMessage());
        }
        return list;
    }

    public boolean insert(Product p) {
        String sql = "INSERT INTO products (category_id, sku, product_name, purchase_price, selling_price, stock, min_stock) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try {
            Connection conn = DatabaseConfig.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            
            stmt.setInt(1, p.getCategoryId());
            stmt.setString(2, p.getSku());
            stmt.setString(3, p.getProductName());
            stmt.setDouble(4, p.getPurchasePrice());
            stmt.setDouble(5, p.getSellingPrice());
            stmt.setInt(6, p.getStock());
            stmt.setInt(7, p.getMinStock());
            
            int rowsInserted = stmt.executeUpdate();
            stmt.close();
            
            return rowsInserted > 0;
        } catch (SQLException e) {
            System.err.println("[ERROR] Gagal tambah produk: " + e.getMessage());
            return false;
        }
    }

    public boolean update(Product p) {
        String sql = "UPDATE products SET category_id=?, sku=?, product_name=?, purchase_price=?, selling_price=?, stock=?, min_stock=? WHERE id=?";
        
        try {
            Connection conn = DatabaseConfig.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            
            stmt.setInt(1, p.getCategoryId());
            stmt.setString(2, p.getSku());
            stmt.setString(3, p.getProductName());
            stmt.setDouble(4, p.getPurchasePrice());
            stmt.setDouble(5, p.getSellingPrice());
            stmt.setInt(6, p.getStock());
            stmt.setInt(7, p.getMinStock());
            stmt.setInt(8, p.getId());
            
            int rowsUpdated = stmt.executeUpdate();
            stmt.close();
            
            return rowsUpdated > 0;
        } catch (SQLException e) {
            System.err.println("[ERROR] Gagal update produk: " + e.getMessage());
            return false;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM products WHERE id=?";
        
        try {
            Connection conn = DatabaseConfig.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);
            
            int rowsDeleted = stmt.executeUpdate();
            stmt.close();
            
            return rowsDeleted > 0;
        } catch (SQLException e) {
            System.err.println("[ERROR] Gagal hapus produk: " + e.getMessage());
            return false;
        }
    }
}