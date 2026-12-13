package dao;

import model.Admin;
import util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Data Access Object for admin authentication against the MySQL admin table.
 */
public class AdminDAO {

    /**
     * Checks username and password in the admin table using a PreparedStatement.
     * Returns an Admin object when valid, or null when invalid.
     */
    public Admin authenticate(String username, String password) {
        String sql = "SELECT admin_id, username, password, full_name FROM admin WHERE username = ? AND password = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Admin(
                            rs.getInt("admin_id"),
                            rs.getString("username"),
                            rs.getString("password"),
                            rs.getString("full_name")
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Database error during admin authentication: " + e.getMessage());
        }

        return null;
    }
}
