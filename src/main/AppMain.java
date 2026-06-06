/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package main;

import views.LoginFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 *
 * @author ADVAN
 */

public class AppMain {
    public static void main(String[] args) {
        // Mengubah tampilan GUI Swing menjadi seperti tampilan OS bawaan (Modern look)
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Menjalankan GUI di thread yang aman (Event Dispatch Thread)
        SwingUtilities.invokeLater(() -> {
            LoginFrame login = new LoginFrame();
            login.setVisible(true);
        });
    }
}