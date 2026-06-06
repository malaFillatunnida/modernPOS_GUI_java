/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package views;

import services.DashboardService;
import utils.UserSession;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
/**
 *
 * @author ADVAN
 */

public class DashboardFrame extends JFrame {

    private DashboardService dashboardService;
    private JLabel lblValProduct;
    private JLabel lblValIncome;

    // Warna Tema Modern
    private final Color COLOR_SIDEBAR = new Color(44, 62, 80); // Biru Gelap
    private final Color COLOR_HEADER = new Color(236, 240, 241); // Abu-abu terang
    private final Color COLOR_BG = new Color(245, 246, 250); // Background konten

    public DashboardFrame() {
        this.dashboardService = new DashboardService();
        initComponents();
    }

    private void initComponents() {
        setTitle("Modern POS - Enterprise Dashboard");
        setSize(1024, 720); // Resolusi standar HD
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // 1. MEMBUAT SIDEBAR (Kiri)
        JPanel sidebarPanel = new JPanel();
        sidebarPanel.setPreferredSize(new Dimension(220, 0));
        sidebarPanel.setBackground(COLOR_SIDEBAR);
        sidebarPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 20));

        JLabel lblLogo = new JLabel("MODERN POS");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblLogo.setForeground(Color.WHITE);
        sidebarPanel.add(lblLogo);

        // Tombol-tombol Sidebar
        sidebarPanel.add(createMenuButton("Dashboard"));
        
//        sidebarPanel.add(createMenuButton("Produk (Master)"));
        JButton btnProduk = createMenuButton("Produk (Master)");
        btnProduk.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Membuka form produk secara non-blocking (DISPOSE_ON_CLOSE)
                new ProductFrame().setVisible(true);
            }
        });
        sidebarPanel.add(btnProduk);
        
//        sidebarPanel.add(createMenuButton("Transaksi POS"));
        JButton btnPos = createMenuButton("Transaksi POS");
        btnPos.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Membuka layar kasir
                new PosFrame().setVisible(true);
            }
        });
        sidebarPanel.add(btnPos);
        
//        sidebarPanel.add(createMenuButton("Laporan"));
        JButton btnLaporan = createMenuButton("Laporan");
        btnLaporan.addActionListener(e -> new ReportFrame().setVisible(true));
        sidebarPanel.add(btnLaporan);
        
//        sidebarPanel.add(createMenuButton("Pengaturan"));
        JButton btnSet = createMenuButton("Pengaturan");
        btnSet.addActionListener(e -> new SettingFrame().setVisible(true));
        sidebarPanel.add(btnSet);

        // 2. MEMBUAT HEADER (Atas)
        JPanel headerPanel = new JPanel();
        headerPanel.setPreferredSize(new Dimension(0, 60));
        headerPanel.setBackground(COLOR_HEADER);
        headerPanel.setLayout(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));

        // Info User di Header
        // GANTI MENJADI INI:
        JLabel lblUserInfo = new JLabel("Halo, " + utils.UserSession.getUsername() + " | Akses: " + utils.UserSession.getRole());
        lblUserInfo.setFont(new Font("Segoe UI", Font.BOLD, 14));
        headerPanel.add(lblUserInfo, BorderLayout.WEST);

        // Tombol Logout
        JButton btnLogout = new JButton("Logout");
        btnLogout.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnLogout.setBackground(new Color(231, 76, 60)); // Merah
        btnLogout.setForeground(Color.BLACK);
        btnLogout.setFocusPainted(false);
        btnLogout.addActionListener(e -> logout());
        
        JPanel pnlLogout = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 15));
        pnlLogout.setOpaque(false);
        pnlLogout.add(btnLogout);
        headerPanel.add(pnlLogout, BorderLayout.EAST);
        
        // --- VALIDASI OTORITAS MENU (PHASE 10) ---
        String currentRole = utils.UserSession.getRole();
        
        if ("CASHIER".equals(currentRole)) {
            // Jika Kasir, sembunyikan menu-menu milik SuperAdmin
            btnProduk.setVisible(false);
            btnLaporan.setVisible(false);
            btnSet.setVisible(false);
            
            JLabel lblRole = new JLabel("AKSES: KASIR", SwingConstants.CENTER);
            lblRole.setForeground(Color.YELLOW);
            sidebarPanel.add(lblRole);
        } else {
            JLabel lblRole = new JLabel("AKSES: SUPERADMIN", SwingConstants.CENTER);
            lblRole.setForeground(Color.GREEN);
            sidebarPanel.add(lblRole);
        }
        // ------------------------------------------

        // Masukkan tombol ke panel berdasarkan hak akses
        sidebarPanel.add(btnPos);
        if (!"CASHIER".equals(currentRole)) {
            sidebarPanel.add(btnProduk);
            sidebarPanel.add(btnLaporan);
            sidebarPanel.add(btnSet);
        }
        
        // Buat tombol baru (letakan bersama pembuatan tombol-tombol lain)
        JButton btnUser = new JButton("Manajemen User");
        btnUser.addActionListener(e -> new UserFrame().setVisible(true));
        
        // Letakkan logika ini di bagian Validasi Otoritas (SuperAdmin Only)
        if (!"CASHIER".equals(utils.UserSession.getRole())) {
            sidebarPanel.add(btnProduk);
            sidebarPanel.add(btnLaporan);
            sidebarPanel.add(btnSet);
            sidebarPanel.add(btnUser); 
        }
        
        sidebarPanel.add(btnLogout);
        
        // 3. MEMBUAT KONTEN UTAMA (Tengah)
        JPanel contentPanel = new JPanel();
        contentPanel.setBackground(COLOR_BG);
        contentPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 30, 30));

        // Inisialisasi Label kosong terlebih dahulu
        lblValProduct = new JLabel("0");
        lblValProduct.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblValProduct.setForeground(Color.WHITE);

        lblValIncome = new JLabel("Rp 0");
        lblValIncome.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblValIncome.setForeground(Color.WHITE);

        contentPanel.add(createStatCard("Total Produk", lblValProduct, new Color(52, 152, 219)));
        contentPanel.add(createStatCard("Pendapatan Hari Ini", lblValIncome, new Color(46, 204, 113)));

        // 4. MENGGABUNGKAN SEMUA PANEL KE FRAME
        add(sidebarPanel, BorderLayout.WEST);
        add(headerPanel, BorderLayout.NORTH);
        add(contentPanel, BorderLayout.CENTER);
        
        // Event Listener: Otomatis memuat ulang data saat Dashboard diklik / kembali dari halaman POS
        this.addWindowFocusListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowGainedFocus(java.awt.event.WindowEvent e) {
                refreshDashboardData();
            }
        });
    }
    
    private void refreshDashboardData() {
        // Tarik data terbaru dari database secara diam-diam
        String totalProduct = String.valueOf(dashboardService.getTotalProducts());
        String todayIncome = dashboardService.getTodayIncomeFormatted();
        
        // Update label di layar
        lblValProduct.setText(totalProduct);
        lblValIncome.setText(todayIncome);
    }

    // --- Helper Method untuk membuat Tombol Menu ---
    private JButton createMenuButton(String text) {
        JButton btn = new JButton(text);
        btn.setPreferredSize(new Dimension(200, 40));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(COLOR_SIDEBAR);
        btn.setForeground(Color.BLACK);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        return btn;
    }
    
    // --- Helper Method untuk membuat Card Statistik (UPDATE PHASE 7) ---
    private JPanel createStatCard(String title, JLabel lblValueComponent, Color bgColor) {
        JPanel card = new JPanel();
        card.setPreferredSize(new Dimension(250, 120));
        card.setBackground(bgColor);
        card.setLayout(new GridLayout(2, 1));
        card.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(Color.WHITE);

        // Kita tidak membuat "new JLabel(value)" lagi, 
        // tapi langsung memasukkan JLabel yang dikirim dari parameter
        card.add(lblTitle);
        card.add(lblValueComponent);
        return card;
    }

    // --- Method Logout ---
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this, "Apakah Anda yakin ingin keluar?", "Konfirmasi Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            UserSession.clearSession(); // Bersihkan sesi
            this.dispose(); // Tutup Dashboard
            new LoginFrame().setVisible(true); // Buka kembali Login
        }
    }
}