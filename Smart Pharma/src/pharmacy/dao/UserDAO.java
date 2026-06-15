package pharmacy.dao;

import pharmacy.model.User;
import pharmacy.util.DatabaseConnection;

import java.sql.*;

/**
 * Data Access Object for User authentication and management.
 */
public class UserDAO {

    /**
     * Authenticate a user by username and password.
     * Returns User object if valid, null otherwise.
     */
    public User authenticate(String username, String password) {
        String sql = "SELECT id, username, role, full_name FROM users WHERE username = ? AND password = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new User(
                    rs.getInt("id"),
                    rs.getString("username"),
                    rs.getString("role"),
                    rs.getString("full_name")
                );
            }
        } catch (SQLException e) {
            System.err.println("[UserDAO] Authentication error: " + e.getMessage());
        }
        return null;
    }

    /**
     * Add a new user (Admin only).
     */
    public boolean addUser(User user) {
        String sql = "INSERT INTO users (username, password, role, full_name) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getRole());
            ps.setString(4, user.getFullName());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[UserDAO] Add user error: " + e.getMessage());
            return false;
        }
    }
}
