package tokokomputer.controller;

import tokokomputer.dao.SparepartDAO;
import tokokomputer.model.Sparepart;

import java.sql.SQLException;
import java.util.List;

/**
 * Controller pada pola MVC: menjembatani View (form Swing) dengan
 * Model/DAO (SparepartDAO). View TIDAK boleh memanggil DAO secara
 * langsung -- semua proses bisnis dan validasi data lewat sini.
 */
public class SparepartController {

    private final SparepartDAO dao = new SparepartDAO();

    public List<Sparepart> getAllSparepart() throws SQLException {
        return dao.getAll();
    }

    public List<Sparepart> cariSparepart(String keyword) throws SQLException {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllSparepart();
        }
        return dao.search(keyword.trim());
    }

    /**
     * Menambah data baru.
     * @throws IllegalArgumentException jika validasi gagal
     */
    public void tambahSparepart(Sparepart sp) throws SQLException {
        validasi(sp);
        if (dao.isKodeExist(sp.getKode())) {
            throw new IllegalArgumentException("Kode '" + sp.getKode() + "' sudah digunakan. Gunakan kode lain.");
        }
        dao.insert(sp);
    }

    public void ubahSparepart(Sparepart sp) throws SQLException {
        validasi(sp);
        dao.update(sp);
    }

    public void hapusSparepart(String kode) throws SQLException {
        dao.delete(kode);
    }

    /** Validasi data sebelum disimpan ke database. */
    private void validasi(Sparepart sp) {
        if (sp.getKode() == null || sp.getKode().trim().isEmpty()) {
            throw new IllegalArgumentException("Kode tidak boleh kosong.");
        }
        if (sp.getNama() == null || sp.getNama().trim().isEmpty()) {
            throw new IllegalArgumentException("Nama tidak boleh kosong.");
        }
        if (sp.getMerk() == null || sp.getMerk().trim().isEmpty()) {
            throw new IllegalArgumentException("Merk tidak boleh kosong.");
        }
        if (sp.getStok() < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif.");
        }
        if (sp.getHarga() < 0) {
            throw new IllegalArgumentException("Harga tidak boleh negatif.");
        }
    }
}
