package tokokomputer.controller;

import tokokomputer.dao.UserDAO;
import tokokomputer.model.User;

import java.sql.SQLException;

public class LoginController {

    private final UserDAO userDAO = new UserDAO();

    /** Mengembalikan User jika login berhasil, null jika username/password salah. */
    public User login(String username, String password) throws SQLException {
        if (username == null || username.trim().isEmpty()
                || password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Username dan password wajib diisi.");
        }
        return userDAO.validateLogin(username.trim(), password);
    }
}
