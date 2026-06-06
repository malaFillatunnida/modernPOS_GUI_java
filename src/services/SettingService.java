/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package services;

import repositories.SettingRepository;
import java.util.Map;

/**
 *
 * @author ADVAN
 */

public class SettingService {
    private SettingRepository settingRepo = new SettingRepository();

    public Map<String, String> getSettings() {
        return settingRepo.getAllSettings();
    }

    public void saveSettings(String name, String address, String tax) {
        settingRepo.updateSetting("store_name", name);
        settingRepo.updateSetting("store_address", address);
        settingRepo.updateSetting("tax_percentage", tax);
    }
}