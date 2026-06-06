/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package services;

import models.User;
import repositories.AuthRepository;
import helpers.PasswordHelper;
import utils.UserSession;

/**
 *
 * @author ADVAN
 */

public class AuthService {
    private AuthRepository authRepo;

    public AuthService() {
        this.authRepo = new AuthRepository();
    }

    public boolean login(String username, String password) {
        // 1. Cari user di database
        User user = authRepo.getUserByUsername(username);

        // 2. Jika user ditemukan
        if (user != null) {
            // 3. Verifikasi password dengan Bcrypt melalui PasswordHelper
            if (PasswordHelper.verifyPassword(password, user.getPassword())) {
                
                // 4. Sinkronisasi Mutlak Sesi Pengguna
                UserSession.setLoginSession(
                    user.getId(), 
                    user.getUsername(), 
                    user.getRole()
                );
                
                return true; // Login Sukses
            }
        }
        return false; // Login Gagal
    }
}