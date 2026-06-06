/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package views;

import models.CartItem;
import javax.swing.*;
import java.awt.*;
import java.awt.print.PrinterException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 *
 * @author ADVAN
 */

public class ReceiptDialog extends JDialog {
    private JTextArea txtReceipt;
    private JButton btnPrint;

    public ReceiptDialog(JFrame parent, List<CartItem> cart, double sub, double tax, double total, double cash, double change) {
        super(parent, "Struk Pembayaran", true); // 'true' membuatnya menjadi Modal Dialog
        setSize(350, 500);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        // Area Teks Struk
        txtReceipt = new JTextArea();
        txtReceipt.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtReceipt.setEditable(false);
        txtReceipt.setBackground(Color.WHITE);
        
        // Membangun format string struk
        StringBuilder sb = new StringBuilder();
        sb.append("================================\n");
        sb.append("           MODERN POS           \n");
        sb.append("     Jl. Arsitektur Java No. 1  \n");
        sb.append("================================\n");
        sb.append("Tanggal: ").append(new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date())).append("\n");
        sb.append("Kasir  : Admin\n");
        sb.append("--------------------------------\n");
        
        for(CartItem item : cart) {
            sb.append(item.getProductName()).append("\n");
            // Format: Qty x Harga = Subtotal
            sb.append(String.format("%-4d x %10.0f = %10.0f\n", item.getQty(), item.getPrice(), item.getSubTotal()));
        }
        
        sb.append("--------------------------------\n");
        sb.append(String.format("Sub Total   : Rp %,12.0f\n", sub));
        sb.append(String.format("PPN (11%%)   : Rp %,12.0f\n", tax));
        sb.append(String.format("TOTAL BAYAR : Rp %,12.0f\n", total));
        sb.append(String.format("CASH/TUNAI  : Rp %,12.0f\n", cash));
        sb.append(String.format("KEMBALIAN   : Rp %,12.0f\n", change));
        sb.append("================================\n");
        sb.append("   TERIMA KASIH ATAS KUNJUNGAN  \n");
        sb.append("          ANDA HARI INI         \n");
        sb.append("================================\n");
        
        txtReceipt.setText(sb.toString());

        // Tombol Print
        btnPrint = new JButton("Print Struk Ke Printer / PDF");
        btnPrint.setBackground(new Color(39, 174, 96));
        btnPrint.setForeground(Color.BLACK);
        btnPrint.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnPrint.addActionListener(e -> {
            try {
                // Memanggil dialog Printer bawaan sistem operasi
                txtReceipt.print(); 
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(this, "Gagal mencetak struk: " + ex.getMessage());
            }
        });

        add(new JScrollPane(txtReceipt), BorderLayout.CENTER);
        add(btnPrint, BorderLayout.SOUTH);
    }
}