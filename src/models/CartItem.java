/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package models;

/**
 *
 * @author ADVAN
 */

public class CartItem {
    private int productId;
    private String sku;
    private String productName;
    private int qty;
    private double price;
    private double subTotal;

    public CartItem(int productId, String sku, String productName, int qty, double price) {
        this.productId = productId;
        this.sku = sku;
        this.productName = productName;
        this.qty = qty;
        this.price = price;
        this.subTotal = qty * price;
    }

    public int getProductId() { return productId; }
    public String getSku() { return sku; }
    public String getProductName() { return productName; }
    
    public int getQty() { return qty; }
    public void addQty(int amount) { 
        this.qty += amount; 
        this.subTotal = this.qty * this.price; 
    }

    public double getPrice() { return price; }
    public double getSubTotal() { return subTotal; }
}