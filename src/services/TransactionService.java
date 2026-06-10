/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package services;

import models.CartItem;
import models.Product;
import repositories.TransactionRepository;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author ADVAN
 */

public class TransactionService {
    private TransactionRepository transactionRepo;
    private List<CartItem> cart;

    public TransactionService() {
        this.transactionRepo = new TransactionRepository();
        this.cart = new ArrayList<>();
    }

    public List<CartItem> getCart() {
        return cart;
    }

    // Menambahkan barang ke keranjang melalui Scanner Barcode
    public String addProductToCart(String sku) {
        Product p = transactionRepo.getProductBySku(sku);
        
        if (p == null) return "Produk tidak ditemukan!";
        if (p.getStock() <= 0) return "Stok habis untuk produk ini!";

        // Cek apakah barang sudah ada di keranjang, jika ada tambahkan Qty saja
        for (CartItem item : cart) {
            if (item.getSku().equals(sku)) {
                if (item.getQty() >= p.getStock()) return "Stok tidak mencukupi!";
                item.addQty(1);
                return "SUCCESS";
            }
        }

        // Jika belum ada, buat baris baru di keranjang
        cart.add(new CartItem(p.getId(), p.getSku(), p.getProductName(), 1, p.getSellingPrice()));
        return "SUCCESS";
    }

    public void clearCart() {
        cart.clear();
    }

    public double calculateSubTotal() {
        double sub = 0;
        for (CartItem item : cart) {
            sub += item.getSubTotal();
        }
        return sub;
    }

    public double calculateTax(double subTotal) {
        return subTotal * 0.12; // Contoh Pajak PPN 12% (Di enterprise nyata, ini diambil dari tabel Settings)
    }

    // Proses Checkout
    public String checkout(int userId, double cashGiven) {
        if (cart.isEmpty()) return "Keranjang masih kosong!";

        double subTotal = calculateSubTotal();
        double tax = calculateTax(subTotal);
        double grandTotal = subTotal + tax;
        
        if (cashGiven < grandTotal) {
            return "Uang pembayaran kurang!";
        }

        double change = cashGiven - grandTotal;

        boolean success = transactionRepo.saveTransaction(userId, subTotal, tax, grandTotal, cashGiven, change, cart);
        
        if (success) {
            clearCart();
            return "SUCCESS|" + change; // Mengembalikan string sukses dan jumlah kembalian
        } else {
            return "Gagal menyimpan transaksi ke database.";
        }
    }
}