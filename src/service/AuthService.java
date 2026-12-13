package service;

import dao.AdminDAO;
import model.Admin;

/**
 * Handles admin login and logout business logic separately from JDBC code.
 */
public class AuthService {

    private final AdminDAO adminDAO;
    private Admin loggedInAdmin;

    public AuthService() {
        this.adminDAO = new AdminDAO();
        this.loggedInAdmin = null;
    }

    /**
     * Validates non-empty input and authenticates the admin via AdminDAO.
     */
    public Admin login(String username, String password) {
        if (username == null || username.trim().isEmpty()
                || password == null || password.isEmpty()) {
            return null;
        }

        Admin admin = adminDAO.authenticate(username.trim(), password);
        if (admin != null) {
            this.loggedInAdmin = admin;
        }
        return admin;
    }

    /**
     * Clears the current logged-in admin session.
     */
    public void logout() {
        this.loggedInAdmin = null;
    }

    public boolean isLoggedIn() {
        return loggedInAdmin != null;
    }

    public Admin getLoggedInAdmin() {
        return loggedInAdmin;
    }
}
