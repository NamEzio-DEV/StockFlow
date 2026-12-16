package dao;

import model.User;
import util.DbConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDao {

    /** Tra ve null neu khong ton tai. */
    public User findByUsername(String username) {
        String sql = "SELECT u.user_id, u.role_id, r.role_name, u.username, u.password_hash, u.full_name, u.phone, u.is_active "
                + "FROM users u JOIN roles r ON r.role_id = u.role_id WHERE u.username = ?";
        try (Connection c = DbConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new User(rs.getInt(1), rs.getInt(2), rs.getString(3), rs.getString(4), rs.getString(5),
                        rs.getString(6), rs.getString(7), rs.getBoolean(8));
            }
        } catch (SQLException e) {
            throw DbConnection.translate(e);
        }
    }

    public void updatePassword(int userId, String newHash) {
        try (Connection c = DbConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE users SET password_hash = ? WHERE user_id = ?")) {
            ps.setString(1, newHash);
            ps.setInt(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw DbConnection.translate(e);
        }
    }
}
