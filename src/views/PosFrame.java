/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package views;

import models.CartItem;
import services.TransactionService;
import utils.UserSession;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.ArrayList;

/**
 *
 * @author ADVAN
 */

public class PosFrame extends JFrame {

    private TransactionService posService;
    private JTable tableCart;
    private DefaultTableModel tableModel;
    private JTextField txtSku, txtCash;
    private JLabel lblSubTotal, lblTax, lblGrandTotal, lblChange;
    private JButton btnPay, btnClear;

    // Variabel state perhitungan
    private double currentGrandTotal = 0;

    public PosFrame() {
        posService = new TransactionService();
        initComponents();
    }

    private void initComponents() {
        setTitle("Layar Kasir (Point of Sale)");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // --- 1. PANEL ATAS (BARCODE SCANNER) ---
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        topPanel.setBackground(new Color(41, 128, 185));
        
        JLabel lblScan = new JLabel("Scan SKU / Barcode:");
        lblScan.setForeground(Color.WHITE);
        lblScan.setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        txtSku = new JTextField(20);
        txtSku.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        
        // Listener saat kasir menekan ENTER pada field Barcode
        txtSku.addActionListener(e -> processScanBarcode());

        topPanel.add(lblScan);
        topPanel.add(txtSku);

        // --- 2. PANEL TENGAH (TABEL KERANJANG) ---
        String[] cols = {"SKU", "Nama Produk", "Harga", "Qty", "Subtotal"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tableCart = new JTable(tableModel);
        tableCart.setRowHeight(25);
        tableCart.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(tableCart);

        // --- 3. PANEL KANAN (PERHITUNGAN & PEMBAYARAN) ---
        JPanel rightPanel = new JPanel(new GridLayout(10, 1, 5, 5));
        rightPanel.setPreferredSize(new Dimension(300, 0));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        Font fontLabel = new Font("Segoe UI", Font.PLAIN, 14);
        Font fontValue = new Font("Segoe UI", Font.BOLD, 18);

        lblSubTotal = createDisplayLabel("Rp 0", fontValue, Color.BLACK);
        lblTax = createDisplayLabel("Rp 0", fontValue, Color.RED);
        lblGrandTotal = createDisplayLabel("Rp 0", new Font("Segoe UI", Font.BOLD, 24), new Color(39, 174, 96));
        lblChange = createDisplayLabel("Rp 0", fontValue, Color.BLUE);

        txtCash = new JTextField("0");
        txtCash.setFont(fontValue);
        txtCash.setHorizontalAlignment(SwingConstants.RIGHT);

        rightPanel.add(new JLabel("Sub Total:")); rightPanel.add(lblSubTotal);
        rightPanel.add(new JLabel("Pajak (PPN 12%):")); rightPanel.add(lblTax);
        rightPanel.add(new JLabel("TOTAL BAYAR:")); rightPanel.add(lblGrandTotal);
        rightPanel.add(new JLabel("Uang Tunai / Cash:")); rightPanel.add(txtCash);
        rightPanel.add(new JLabel("Kembalian:")); rightPanel.add(lblChange);

        // --- 4. PANEL BAWAH (TOMBOL AKSI) ---
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPay = new JButton("BAYAR (CHECKOUT)");
        btnPay.setBackground(new Color(39, 174, 96));
        btnPay.setForeground(Color.BLACK);
        btnPay.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnPay.setPreferredSize(new Dimension(200, 40));
        
        btnClear = new JButton("BATAL / CLEAR");
        btnClear.setBackground(new Color(231, 76, 60));
        btnClear.setForeground(Color.BLACK);
        btnClear.setFont(new Font("Segoe UI", Font.BOLD, 16));

        btnPay.addActionListener(e -> processCheckout());
        btnClear.addActionListener(e -> clearAll());

        bottomPanel.add(btnClear);
        bottomPanel.add(btnPay);

        // Susun ke Frame
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(rightPanel, BorderLayout.EAST);
        add(bottomPanel, BorderLayout.SOUTH);

        // Fokus ke textfield scanner secara otomatis
        SwingUtilities.invokeLater(() -> txtSku.requestFocus());
    }

    private JLabel createDisplayLabel(String text, Font font, Color color) {
        JLabel lbl = new JLabel(text, SwingConstants.RIGHT);
        lbl.setFont(font);
        lbl.setForeground(color);
        return lbl;
    }

    private void processScanBarcode() {
        String sku = txtSku.getText().trim();
        if (sku.isEmpty()) return;

        String result = posService.addProductToCart(sku);
        if (result.equals("SUCCESS")) {
            refreshCartTable();
            txtSku.setText(""); // Kosongkan scanner
            txtSku.requestFocus(); // Fokuskan kembali untuk scan barang berikutnya
        } else {
            JOptionPane.showMessageDialog(this, result, "Peringatan", JOptionPane.WARNING_MESSAGE);
            txtSku.selectAll();
        }
    }

    private void refreshCartTable() {
        tableModel.setRowCount(0);
        List<CartItem> cart = posService.getCart();
        
        for (CartItem item : cart) {
            Object[] row = {
                item.getSku(), item.getProductName(), 
                String.format("Rp %,.0f", item.getPrice()), 
                item.getQty(), 
                String.format("Rp %,.0f", item.getSubTotal())
            };
            tableModel.addRow(row);
        }
        updateCalculations();
    }

    private void updateCalculations() {
        double subTotal = posService.calculateSubTotal();
        double tax = posService.calculateTax(subTotal);
        currentGrandTotal = subTotal + tax;

        lblSubTotal.setText(String.format("Rp %,.0f", subTotal));
        lblTax.setText(String.format("Rp %,.0f", tax));
        lblGrandTotal.setText(String.format("Rp %,.0f", currentGrandTotal));
    }
    
    private void processCheckout() {
        try {
            
            double cash = Double.parseDouble(txtCash.getText().replace(".", ""));

            // Simpan data struk sebelum checkout
            double subTotal = posService.calculateSubTotal();
            double tax = posService.calculateTax(subTotal);
            double grandTotal = subTotal + tax;

            List<CartItem> receiptCart = new ArrayList<>(posService.getCart());

            int userId = UserSession.getUserId();

            String result = posService.checkout(userId, cash);

            if (result.startsWith("SUCCESS")) {
                String[] split = result.split("\\|");
                double change = Double.parseDouble(split[1]);
                
                lblChange.setText(String.format("Rp %,.0f", change));
                JOptionPane.showMessageDialog(this, "Transaksi Berhasil!\nKembalian: Rp " + String.format("%,.0f", change), "Sukses", JOptionPane.INFORMATION_MESSAGE);
                
                // Panggil Dialog Struk (Akan menahan eksekusi kode di bawahnya sampai dialog ditutup)
                new ReceiptDialog(this, receiptCart, subTotal, tax, grandTotal, cash, change).setVisible(true);
                // ----------------------------------------------

                // clearAll baru akan berjalan SETELAH dialog struk ditutup kasir
                clearAll(); 
            } else {
                JOptionPane.showMessageDialog(this, result, "Pembayaran Gagal", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Masukkan nominal uang cash dengan benar (Hanya Angka)!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearAll() {
        posService.clearCart();
        refreshCartTable();
        txtCash.setText("0");
        lblChange.setText("Rp 0");
        txtSku.requestFocus();
    }
}