/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

/**
 *
 * @author REZANUR AZIZAH
 */
public class AuthDAO {
    private static final String DEMO_USER = "admin";
    private static final String DEMO_PASS = "admin123";

    public boolean login(String username, String password) {
        return DEMO_USER.equals(username) && DEMO_PASS.equals(password);
    }
}
