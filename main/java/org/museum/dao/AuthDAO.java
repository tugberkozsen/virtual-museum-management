package org.museum.dao;

import org.museum.db.DatabaseConnection;
import org.museum.model.User;
import org.museum.security.PasswordHasher;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class AuthDAO {

    private static final Logger LOGGER = Logger.getLogger(AuthDAO.class.getName());

    private static final String AUTH_QUERY =
            "SELECT user_id, username, full_name, email, password_hash, role " +
                    "FROM User " +
                    "WHERE username = ? AND is_active = 1 " +
                    "LIMIT 1";


    public User authenticate(String username, String password) {

        Connection conn = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement ps = conn.prepareStatement(AUTH_QUERY)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    String storedHash = rs.getString("password_hash");

                    if (PasswordHasher.verify(password.toCharArray(), storedHash)) {
                        User user = new User();
                        user.setUserId(rs.getInt("user_id"));
                        user.setUsername(rs.getString("username"));
                        user.setFullName(rs.getString("full_name"));
                        user.setEmail(rs.getString("email"));
                        user.setRole(rs.getString("role"));

                        LOGGER.info("Authentication SUCCESS for user: " + username
                                + "  [role=" + user.getRole() + "]");
                        return user;
                    }
                }

                LOGGER.warning("Authentication FAILED for username: " + username);
                return null;

            }

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Database error during authentication for: " + username, e);
            return null;
        }
    }

    public boolean usernameExists(String username) {
        final String sql = "SELECT 1 FROM User WHERE username = ? LIMIT 1";
        Connection conn = DatabaseConnection.getInstance().getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error checking username existence: " + username, e);
            return false;
        }
    }
}