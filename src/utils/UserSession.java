/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package utils;

/**
 *
 * @author ADVAN
 */

public class UserSession {
    private static int userId;
    private static String username;
    private static String role;

    // Nama method disesuaikan dengan panggilan di AuthService Anda
    public static void setLoginSession(int id, String uname, String urole) {
        userId = id;
        username = uname;
        role = urole;
    }

    public static int getUserId() { return userId; }
    public static String getUsername() { return username; }
    public static String getRole() { return role; }

    public static void clearSession() {
        userId = 0;
        username = null;
        role = null;
    }

    public static String getFullName() {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }
}