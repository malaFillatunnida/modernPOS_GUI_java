/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package views;

import models.TransactionHistory;
import services.ReportService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 *
 * @author ADVAN
 */

public class ReportFrame extends JFrame {

    private ReportService reportService;
    private JTable tableReport;
    private DefaultTableModel tableModel;

    public ReportFrame() {
        this.reportService = new ReportService();
        initComponents();
        loadReportData();
    }

    private void initComponents() {
        setTitle("Laporan Transaksi Penjualan");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Judul Laporan
        JLabel lblTitle = new JLabel("Riwayat Transaksi Penjualan", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
        add(lblTitle, BorderLayout.NORTH);

        // Tabel Laporan
        String[] cols = {"No. Invoice", "Tanggal Waktu", "Sub Total", "Pajak (PPN)", "Grand Total"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        
        tableReport = new JTable(tableModel);
        tableReport.setRowHeight(25);
        tableReport.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        JScrollPane scrollPane = new JScrollPane(tableReport);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 15, 15, 15));
        
        add(scrollPane, BorderLayout.CENTER);
        
        // --- KODE BARU (PHASE 8) TOMBOL CETAK LAPORAN ---
        JButton btnPrint = new JButton("Cetak / Ekspor Laporan (PDF)");
        btnPrint.setBackground(new Color(41, 128, 185));
        btnPrint.setForeground(Color.BLACK);
        btnPrint.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnPrint.setPreferredSize(new Dimension(0, 40));
        
        btnPrint.addActionListener(e -> {
            try {
                // Java JTable memiliki fitur print instan
                java.text.MessageFormat header = new java.text.MessageFormat("Laporan Transaksi Modern POS");
                java.text.MessageFormat footer = new java.text.MessageFormat("Halaman {0}");
                boolean complete = tableReport.print(JTable.PrintMode.FIT_WIDTH, header, footer);
                
                if (complete) {
                    JOptionPane.showMessageDialog(this, "Laporan berhasil dicetak!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (java.awt.print.PrinterException ex) {
                JOptionPane.showMessageDialog(this, "Gagal mencetak laporan: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        add(btnPrint, BorderLayout.SOUTH);
    }

    private void loadReportData() {
        tableModel.setRowCount(0);
        List<TransactionHistory> list = reportService.getTransactionReport();
        
        for (TransactionHistory th : list) {
            Object[] row = {
                th.getInvoiceNumber(),
                th.getTransactionDate(),
                String.format("Rp %,.0f", th.getSubTotal()),
                String.format("Rp %,.0f", th.getTax()),
                String.format("Rp %,.0f", th.getGrandTotal())
            };
            tableModel.addRow(row);
        }
    }
}