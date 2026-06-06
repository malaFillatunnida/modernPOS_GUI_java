/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package repositories;

import config.DatabaseConfig;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

/**
 *
 * @author ADVAN
 */

public class SettingRepository {
    public Map<String, String> getAllSettings() {
        Map<String, String> settings = new HashMap<>();
        try {
            Connection conn = DatabaseConfig.getConnection();
            String sql = "SELECT * FROM settings";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                settings.put(rs.getString("setting_key"), rs.getString("setting_value"));
            }
            rs.close(); stmt.close();
        } catch (SQLException e) { e.printStackTrace(); }
        return settings;
    }

    public void updateSetting(String key, String value) {
        try {
            Connection conn = DatabaseConfig.getConnection();
            String sql = "UPDATE settings SET setting_value = ? WHERE setting_key = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, value);
            stmt.setString(2, key);
            stmt.executeUpdate();
            stmt.close();
        } catch (SQLException e) { e.printStackTrace(); }
    }
}