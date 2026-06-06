/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package views;

import models.Category;
import models.Product;
import services.ProductService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
/**
 *
 * @author ADVAN
 */

public class ProductFrame extends JFrame {
    private ProductService productService;
    private JTable table;
    private DefaultTableModel tableModel;
    private JComboBox<Category> cmbCategory;
    private JTextField txtSku, txtName, txtPurchasePrice, txtSellingPrice, txtStock, txtMinStock;
    private JButton btnSave, btnDelete, btnClear;
    private int selectedProductId = -1; // Menampung ID produk yang sedang diklik di tabel

    public ProductFrame() {
        productService = new ProductService();
        initComponents();
        loadCategoryCombo();
        loadProductTable();
    }

    private void initComponents() {
        setTitle("Master Data - Manajemen Produk");
        setSize(900, 550);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Hanya menutup form ini, bukan seluruh aplikasi
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // 1. PANEL FORM INPUT (KIRI)
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Form Input Produk"));
        formPanel.setPreferredSize(new Dimension(320, 0));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Komponen Form
        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(new JLabel("SKU/Barcode:"), gbc);
        txtSku = new JTextField(); gbc.gridx = 1; formPanel.add(txtSku, gbc);

        gbc.gridx = 0; gbc.gridy = 1; formPanel.add(new JLabel("Nama Produk:"), gbc);
        txtName = new JTextField(); gbc.gridx = 1; formPanel.add(txtName, gbc);

        gbc.gridx = 0; gbc.gridy = 2; formPanel.add(new JLabel("Kategori:"), gbc);
        cmbCategory = new JComboBox<>(); gbc.gridx = 1; formPanel.add(cmbCategory, gbc);

        gbc.gridx = 0; gbc.gridy = 3; formPanel.add(new JLabel("Harga Beli:"), gbc);
        txtPurchasePrice = new JTextField("0"); gbc.gridx = 1; formPanel.add(txtPurchasePrice, gbc);

        gbc.gridx = 0; gbc.gridy = 4; formPanel.add(new JLabel("Harga Jual:"), gbc);
        txtSellingPrice = new JTextField("0"); gbc.gridx = 1; formPanel.add(txtSellingPrice, gbc);

        gbc.gridx = 0; gbc.gridy = 5; formPanel.add(new JLabel("Stok:"), gbc);
        txtStock = new JTextField("0"); gbc.gridx = 1; formPanel.add(txtStock, gbc);

        gbc.gridx = 0; gbc.gridy = 6; formPanel.add(new JLabel("Min. Stok:"), gbc);
        txtMinStock = new JTextField("5"); gbc.gridx = 1; formPanel.add(txtMinStock, gbc);

        // Panel Tombol Aksi
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnSave = new JButton("Simpan");
        btnDelete = new JButton("Hapus");
        btnClear = new JButton("Clear");
        
        btnSave.setBackground(new Color(46, 204, 113)); btnSave.setForeground(Color.BLACK);
        btnDelete.setBackground(new Color(231, 76, 60)); btnDelete.setForeground(Color.BLACK);

        buttonPanel.add(btnSave); buttonPanel.add(btnDelete); buttonPanel.add(btnClear);
        gbc.gridx = 0; gbc.gridy = 7; gbc.gridwidth = 2; formPanel.add(buttonPanel, gbc);

        // 2. PANEL TABEL (KANAN)
//        String[] columns = {"ID", "SKU", "Nama Produk", "Kategori", "Harga Beli", "Harga Jual", "Stok", "Min"};
        String[] columns = {"No", "SKU", "Nama Produk", "Kategori", "Harga Beli", "Harga Jual", "Stok", "Min"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; } // Membuat tabel Read-Only
        };
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);

        // --- EVENT HANDLERS ---
        // Aksi ketika baris tabel diklik (Mengisi data tabel ke form)
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                selectedProductId = Integer.parseInt(table.getValueAt(row, 0).toString());
                txtSku.setText(table.getValueAt(row, 1).toString());
                txtName.setText(table.getValueAt(row, 2).toString());
                txtPurchasePrice.setText(table.getValueAt(row, 4).toString());
                txtSellingPrice.setText(table.getValueAt(row, 5).toString());
                txtStock.setText(table.getValueAt(row, 6).toString());
                txtMinStock.setText(table.getValueAt(row, 7).toString());
                
                String catName = table.getValueAt(row, 3).toString();
                for (int i = 0; i < cmbCategory.getItemCount(); i++) {
                    if (cmbCategory.getItemAt(i).getCategoryName().equals(catName)) {
                        cmbCategory.setSelectedIndex(i);
                        break;
                    }
                }
            }
        });

        btnSave.addActionListener(e -> actionSave());
        btnDelete.addActionListener(e -> actionDelete());
        btnClear.addActionListener(e -> clearForm());

        // Gabungkan ke Frame Utama
        add(formPanel, BorderLayout.WEST);
        add(scrollPane, BorderLayout.CENTER);
    }

    private void loadCategoryCombo() {
        List<Category> list = productService.getAllCategories();
        cmbCategory.removeAllItems();
        for (Category c : list) {
            cmbCategory.addItem(c);
        }
    }

    private void loadProductTable() {
        tableModel.setRowCount(0); // Reset data tabel
        List<Product> list = productService.getAllProducts();
//        for (Product p : list) {
//            Object[] row = {
//                p.getId(), p.getSku(), p.getProductName(), p.getCategoryName(),
//                p.getPurchasePrice(), p.getSellingPrice(), p.getStock(), p.getMinStock()
//            };
//            tableModel.addRow(row);
//        }
        int no = 1;
        for (Product p : list) {
            Object[] row = {
                no++,
                p.getSku(),
                p.getProductName(),
                p.getCategoryName(),
                p.getPurchasePrice(),
                p.getSellingPrice(),
                p.getStock(),
                p.getMinStock()
            };
            tableModel.addRow(row);
        }
    }

    private void actionSave() {
        try {
            Category selectedCat = (Category) cmbCategory.getSelectedItem();
            if (selectedCat == null) {
                JOptionPane.showMessageDialog(this, "Silakan buat kategori terlebih dahulu di database!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Product p = new Product();
            p.setCategoryId(selectedCat.getId());
            p.setSku(txtSku.getText().trim());
            p.setProductName(txtName.getText().trim());
            p.setPurchasePrice(Double.parseDouble(txtPurchasePrice.getText()));
            p.setSellingPrice(Double.parseDouble(txtSellingPrice.getText()));
            p.setStock(Integer.parseInt(txtStock.getText()));
            p.setMinStock(Integer.parseInt(txtMinStock.getText()));

            boolean isUpdate = (selectedProductId != -1);
            if (isUpdate) p.setId(selectedProductId);

            String result = productService.saveProduct(p, isUpdate);
            if (result.equals("SUCCESS")) {
                JOptionPane.showMessageDialog(this, "Data produk berhasil disimpan!");
                clearForm();
                loadProductTable();
            } else {
                JOptionPane.showMessageDialog(this, result, "Validasi Gagal", JOptionPane.WARNING_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Format angka pada harga/stok tidak valid!", "Error Input", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actionDelete() {
        if (selectedProductId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih produk dari tabel yang ingin dihapus!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus produk ini?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (productService.deleteProduct(selectedProductId)) {
                JOptionPane.showMessageDialog(this, "Produk berhasil dihapus.");
                clearForm();
                loadProductTable();
            }
        }
    }

    private void clearForm() {
        selectedProductId = -1;
        txtSku.setText("");
        txtName.setText("");
        txtPurchasePrice.setText("0");
        txtSellingPrice.setText("0");
        txtStock.setText("0");
        txtMinStock.setText("5");
        table.clearSelection();
    }
}