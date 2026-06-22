package tokokomputer.model;

/**
 * Model (entitas) Sparepart.
 * Merepresentasikan satu baris data pada tabel `sparepart`.
 */
public class Sparepart {

    private String kode;
    private String nama;
    private String merk;
    private int stok;
    private double harga;

    public Sparepart() {
    }

    public Sparepart(String kode, String nama, String merk, int stok, double harga) {
        this.kode = kode;
        this.nama = nama;
        this.merk = merk;
        this.stok = stok;
        this.harga = harga;
    }

    public String getKode() {
        return kode;
    }

    public void setKode(String kode) {
        this.kode = kode;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getMerk() {
        return merk;
    }

    public void setMerk(String merk) {
        this.merk = merk;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        this.stok = stok;
    }

    public double getHarga() {
        return harga;
    }

    public void setHarga(double harga) {
        this.harga = harga;
    }

    @Override
    public String toString() {
        return kode + " - " + nama;
    }
}
