/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package helpers;

import org.mindrot.jbcrypt.BCrypt;

/**
 *
 * @author ADVAN
 */

public class PasswordHelper {
    
    // Method untuk hash password baru (dipakai nanti saat buat user baru)
    public static String hashPassword(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(10));
    }

    // Method untuk verifikasi password saat login
    public static boolean verifyPassword(String plainPassword, String hashedPassword) {
        return BCrypt.checkpw(plainPassword, hashedPassword);
    }
}