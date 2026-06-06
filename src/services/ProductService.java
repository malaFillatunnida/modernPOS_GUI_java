/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package services;

import models.Category;
import models.Product;
import repositories.ProductRepository;
import java.util.List;

/**
 *
 * @author ADVAN
 */

public class ProductService {
    private ProductRepository productRepo;

    public ProductService() {
        this.productRepo = new ProductRepository();
    }

    public List<Product> getAllProducts() {
        return productRepo.getAllProducts();
    }

    public List<Category> getAllCategories() {
        return productRepo.getAllCategories();
    }

    public String saveProduct(Product p, boolean isUpdate) {
        // Logika Bisnis / Validasi Aturan Aturan Enterprise POS
        if (p.getSku().isEmpty() || p.getProductName().isEmpty()) {
            return "SKU dan Nama Produk wajib diisi!";
        }
        if (p.getSellingPrice() < p.getPurchasePrice()) {
            return "Peringatan: Harga jual tidak boleh lebih rendah dari harga beli!";
        }
        if (p.getStock() < 0 || p.getMinStock() < 0) {
            return "Stok tidak boleh bernilai minus!";
        }

        boolean success = isUpdate ? productRepo.update(p) : productRepo.insert(p);
        return success ? "SUCCESS" : "Gagal menyimpan data ke database.";
    }

    public boolean deleteProduct(int id) {
        return productRepo.delete(id);
    }
}