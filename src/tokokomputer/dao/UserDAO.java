package tokokomputer.dao;

import tokokomputer.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Data Access Object untuk tabel `users`, dipakai pada proses login.
 */
public class UserDAO {

    /**
     * Mengecek username + password ke database.
     * Mengembalikan objek User jika cocok, atau null jika tidak ditemukan.
     */
    public User validateLogin(String username, String password) throws SQLException {
        String sql = "SELECT id, username, password FROM users WHERE username = ? AND password = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(rs.getInt("id"), rs.getString("username"), rs.getString("password"));
                }
                return null;
            }
        }
    }
}
