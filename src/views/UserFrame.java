/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package views;

import models.User;
import services.UserService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 *
 * @author ADVAN
 */

public class UserFrame extends JFrame {
    private UserService userService = new UserService();
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JComboBox<String> cbRole;

    public UserFrame() {
        setTitle("Manajemen Pengguna (SuperAdmin)");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // --- PANEL INPUT (KIRI) ---
        JPanel panelInput = new JPanel(new GridLayout(4, 2, 10, 10));
        panelInput.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        panelInput.add(new JLabel("Username Baru:"));
        txtUsername = new JTextField();
        panelInput.add(txtUsername);

        panelInput.add(new JLabel("Password:"));
        txtPassword = new JPasswordField();
        panelInput.add(txtPassword);

        panelInput.add(new JLabel("Akses (Role):"));
        cbRole = new JComboBox<>(new String[]{"CASHIER", "SUPERADMIN"});
        panelInput.add(cbRole);

        JButton btnSimpan = new JButton("Tambah User");
        btnSimpan.setBackground(new Color(41, 128, 185));
        btnSimpan.setForeground(Color.BLACK);
        btnSimpan.addActionListener(e -> simpanUser());
        panelInput.add(new JLabel("")); // Spacer
        panelInput.add(btnSimpan);

        add(panelInput, BorderLayout.NORTH);

        // --- PANEL TABEL (BAWAH) ---
//        tableModel = new DefaultTableModel(new String[]{"ID", "Username", "Role"}, 0);
        tableModel = new DefaultTableModel(new String[]{"No", "ID", "Username", "Role"}, 0);
        table = new JTable(tableModel);
        // Sembunyikan kolom ID asli
        table.getColumnModel().getColumn(1).setMinWidth(0);
        table.getColumnModel().getColumn(1).setMaxWidth(0);
        table.getColumnModel().getColumn(1).setWidth(0);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // --- TOMBOL HAPUS (BAWAH) ---
        JButton btnHapus = new JButton("Hapus User Terpilih");
        btnHapus.setBackground(new Color(192, 57, 43));
        btnHapus.setForeground(Color.BLACK);
        btnHapus.addActionListener(e -> hapusUser());
        add(btnHapus, BorderLayout.SOUTH);

        loadDataUsers(); // Tampilkan data saat layar dibuka
    }

//    private void loadDataUsers() {
//        tableModel.setRowCount(0); // Bersihkan tabel
//        List<User> users = userService.getAllUsers();
//        for (User u : users) {
//            tableModel.addRow(new Object[]{u.getId(), u.getUsername(), u.getRole()});
//        }
//    }
    
    private void loadDataUsers() {
        tableModel.setRowCount(0);
        List<User> users = userService.getAllUsers();
        int no = 1;

        for (User u : users) {
            tableModel.addRow(new Object[]{
                no++,
                u.getId(),
                u.getUsername(),
                u.getRole()
            });
        }
    }

    private void simpanUser() {
        String username = txtUsername.getText();
        String password = new String(txtPassword.getPassword());
        String role = cbRole.getSelectedItem().toString();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Data tidak boleh kosong!");
            return;
        }

        if (userService.createUser(username, password, role)) {
            JOptionPane.showMessageDialog(this, "User berhasil ditambahkan!");
            txtUsername.setText(""); txtPassword.setText("");
            loadDataUsers(); // Refresh tabel
        } else {
            JOptionPane.showMessageDialog(this, "Gagal menambah user!");
        }
    }

    private void hapusUser() {
        int baris = table.getSelectedRow();
        if (baris == -1) {
            JOptionPane.showMessageDialog(this, "Pilih user yang mau dihapus dari tabel!");
            return;
        }

        int idUser = (int) tableModel.getValueAt(baris, 0);
        if (userService.deleteUser(idUser)) {
            JOptionPane.showMessageDialog(this, "User berhasil dihapus!");
            loadDataUsers();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal! Anda tidak bisa menghapus akun Anda sendiri yang sedang aktif.");
        }
    }
}