/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package views;

import services.AuthService;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 *
 * @author ADVAN
 */

public class LoginFrame extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private AuthService authService;

    public LoginFrame() {
        authService = new AuthService();
        initComponents();
    }

    private void initComponents() {
        setTitle("Modern POS - Login");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Tampil di tengah layar
        setResizable(false);

        // Panel Utama
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(null);
        mainPanel.setBackground(Color.WHITE);

        // Judul
        JLabel lblTitle = new JLabel("LOGIN SISTEM");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setBounds(115, 20, 200, 40);
        mainPanel.add(lblTitle);

        // Label & Field Username
        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblUser.setBounds(50, 80, 100, 20);
        mainPanel.add(lblUser);

        txtUsername = new JTextField();
        txtUsername.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtUsername.setBounds(50, 100, 280, 30);
        mainPanel.add(txtUsername);

        // Label & Field Password
        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblPass.setBounds(50, 140, 100, 20);
        mainPanel.add(lblPass);

        txtPassword = new JPasswordField();
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtPassword.setBounds(50, 160, 280, 30);
        mainPanel.add(txtPassword);

        // Button Login
        btnLogin = new JButton("LOGIN");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.setBackground(new Color(41, 128, 185)); // Warna Biru Modern
        btnLogin.setForeground(Color.BLACK);
        btnLogin.setFocusPainted(false);
        btnLogin.setBounds(50, 210, 280, 35);
        mainPanel.add(btnLogin);

        // Action Listener Button Login
        btnLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                prosesLogin();
            }
        });

        add(mainPanel);
    }

    private void prosesLogin() {
        String username = txtUsername.getText();
        String password = new String(txtPassword.getPassword());

        // Validasi input kosong
        if (username.trim().isEmpty() || password.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username dan Password tidak boleh kosong!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Memanggil AuthService yang sekarang mengembalikan tipe boolean
        boolean isLoginSukses = authService.login(username, password);

        if (isLoginSukses) {
            // Sapaan dinamis berdasarkan Role (Phase 10)
            String role = utils.UserSession.getRole();
            JOptionPane.showMessageDialog(this, "Login Berhasil!\nSelamat datang, " + username + " (" + role + ")", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            
            // Buka Dashboard dan tutup layar login
            new DashboardFrame().setVisible(true);
            this.dispose();
        } else {
            // Jika false, tampilkan pesan error
            JOptionPane.showMessageDialog(this, "Username atau Password salah!", "Login Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }
}