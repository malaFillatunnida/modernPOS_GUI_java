/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package views;

import services.SettingService;
import javax.swing.*;
import java.awt.*;
import java.util.Map;

/**
 *
 * @author ADVAN
 */

public class SettingFrame extends JFrame {
    private SettingService service = new SettingService();
    private JTextField txtName, txtAddress, txtTax;

    public SettingFrame() {
        setTitle("Pengaturan Sistem POS");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(4, 2, 10, 10));

        Map<String, String> config = service.getSettings();

        add(new JLabel(" Nama Toko:"));
        txtName = new JTextField(config.get("store_name")); add(txtName);

        add(new JLabel(" Alamat Toko:"));
        txtAddress = new JTextField(config.get("store_address")); add(txtAddress);

        add(new JLabel(" Pajak PPN (%):"));
        txtTax = new JTextField(config.get("tax_percentage")); add(txtTax);

        JButton btnSave = new JButton("Simpan Perubahan");
        btnSave.setBackground(new Color(39, 174, 96));
        btnSave.setForeground(Color.BLACK);
        btnSave.addActionListener(e -> {
            service.saveSettings(txtName.getText(), txtAddress.getText(), txtTax.getText());
            JOptionPane.showMessageDialog(this, "Pengaturan Berhasil Diperbarui!");
            this.dispose();
        });
        
        add(new JLabel("")); // Spacer
        add(btnSave);
    }
}