package tokokomputer.dao;

import tokokomputer.model.Sparepart;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object untuk tabel `sparepart`.
 * Semua query menggunakan PreparedStatement untuk mencegah SQL Injection.
 */
public class SparepartDAO {

    /** Mengambil seluruh data sparepart, diurutkan berdasarkan kode. */
    public List<Sparepart> getAll() throws SQLException {
        String sql = "SELECT kode, nama, merk, stok, harga FROM sparepart ORDER BY kode ASC";
        List<Sparepart> list = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    /** Mencari sparepart berdasarkan kode atau nama (LIKE), diurutkan berdasarkan nama. */
    public List<Sparepart> search(String keyword) throws SQLException {
        String sql = "SELECT kode, nama, merk, stok, harga FROM sparepart "
                   + "WHERE kode LIKE ? OR nama LIKE ? OR merk LIKE ? "
                   + "ORDER BY nama ASC";
        List<Sparepart> list = new ArrayList<>();
        String pattern = "%" + keyword + "%";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /** Mengecek apakah kode sudah dipakai (untuk validasi sebelum insert). */
    public boolean isKodeExist(String kode) throws SQLException {
        String sql = "SELECT 1 FROM sparepart WHERE kode = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Menambah data sparepart baru. */
    public void insert(Sparepart sp) throws SQLException {
        String sql = "INSERT INTO sparepart (kode, nama, merk, stok, harga) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sp.getKode());
            ps.setString(2, sp.getNama());
            ps.setString(3, sp.getMerk());
            ps.setInt(4, sp.getStok());
            ps.setDouble(5, sp.getHarga());
            ps.executeUpdate();
        }
    }

    /** Mengubah data sparepart yang sudah ada (kode tidak berubah / dipakai sebagai key). */
    public void update(Sparepart sp) throws SQLException {
        String sql = "UPDATE sparepart SET nama = ?, merk = ?, stok = ?, harga = ? WHERE kode = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sp.getNama());
            ps.setString(2, sp.getMerk());
            ps.setInt(3, sp.getStok());
            ps.setDouble(4, sp.getHarga());
            ps.setString(5, sp.getKode());
            ps.executeUpdate();
        }
    }

    /** Menghapus data sparepart berdasarkan kode. */
    public void delete(String kode) throws SQLException {
        String sql = "DELETE FROM sparepart WHERE kode = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kode);
            ps.executeUpdate();
        }
    }

    private Sparepart mapRow(ResultSet rs) throws SQLException {
        return new Sparepart(
                rs.getString("kode"),
                rs.getString("nama"),
                rs.getString("merk"),
                rs.getInt("stok"),
                rs.getDouble("harga")
        );
    }
}
