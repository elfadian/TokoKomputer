package tokokomputer.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Kelas utilitas untuk membuka koneksi ke database MySQL.
 *
 * PENTING:
 * - Sesuaikan USER dan PASSWORD dengan akun MySQL di komputer Anda.
 * - Pastikan library "MySQL Connector/J" (mysql-connector-j-x.x.x.jar)
 *   sudah ditambahkan ke project NetBeans (klik kanan project -> Properties
 *   -> Libraries -> Add JAR/Folder).
 */
public class DatabaseConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/tokokomputer_db?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = ""; // ganti sesuai password MySQL Anda

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                "Driver MySQL JDBC tidak ditemukan. "
              + "Tambahkan library MySQL Connector/J ke project terlebih dahulu.", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
