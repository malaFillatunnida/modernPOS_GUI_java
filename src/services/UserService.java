/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package services;

import models.User;
import repositories.UserRepository;
import helpers.PasswordHelper;
import java.util.List;

/**
 *
 * @author ADVAN
 */

public class UserService {
    private UserRepository userRepo;

    public UserService() {
        this.userRepo = new UserRepository();
    }

    public List<User> getAllUsers() {
        return userRepo.getAllUsers();
    }

    public boolean createUser(String username, String rawPassword, String role) {
        // Enkripsi password menggunakan helper BCrypt dari Phase 2
        String hashedPassword = PasswordHelper.hashPassword(rawPassword);
        
        User newUser = new User();
        newUser.setUsername(username);
        newUser.setPassword(hashedPassword);
        newUser.setRole(role);
        
        return userRepo.addUser(newUser);
    }

    public boolean deleteUser(int userId) {
        // Proteksi: Jangan biarkan admin menghapus dirinya sendiri!
        if (userId == utils.UserSession.getUserId()) {
            return false; 
        }
        return userRepo.deleteUser(userId);
    }
}