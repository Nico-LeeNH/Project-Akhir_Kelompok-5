package backend.repository;

import backend.model.HargaTiket;
import backend.model.Pesanan;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Penyimpanan pesanan di database SQLite (satu file, tanpa server), diakses lewat JDBC.
 *
 * Kelas ini mengimplementasikan interface {@link PesananRepository} yang sama dengan
 * {@link PesananMemoriRepository}, sehingga controller dan GUI tidak perlu diubah sama sekali
 * (INTERFACE + POLYMORPHISM). Semua query memakai PreparedStatement agar aman dari SQL injection.
 *
 * Driver JDBC (sqlite-jdbc) hanya dibutuhkan saat program berjalan, bukan saat kompilasi.
 */
public class PesananSqliteRepository implements PesananRepository {

    private static final String SQL_BUAT_TABEL =
            "CREATE TABLE IF NOT EXISTS pesanan ("
                    + "kode TEXT PRIMARY KEY, "
                    + "nama_pemesan TEXT NOT NULL, "
                    + "tanggal_kunjungan TEXT NOT NULL, "   // format ISO yyyy-MM-dd
                    + "kategori TEXT NOT NULL, "
                    + "jumlah INTEGER NOT NULL, "
                    + "total INTEGER NOT NULL)";

    private final String url;

    /**
     * Membuka (atau membuat jika belum ada) database pada file yang diberikan,
     * lalu memastikan tabel pesanan tersedia.
     *
     * @param pathFile lokasi file database, misalnya "data/kebun_binatang.db"
     * @throws PenyimpananException jika driver tidak ada atau database tidak dapat dibuka
     */
    public PesananSqliteRepository(String pathFile) {
        File file = new File(pathFile);
        File folder = file.getAbsoluteFile().getParentFile();
        if (folder != null && !folder.exists() && !folder.mkdirs()) {
            throw new PenyimpananException("Folder database tidak dapat dibuat: " + folder, null);
        }
        this.url = "jdbc:sqlite:" + file.getAbsolutePath();
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new PenyimpananException(
                    "Driver SQLite tidak ditemukan. Pastikan lib/sqlite-jdbc-*.jar ada di classpath.", e);
        }
        try (Connection koneksi = DriverManager.getConnection(url);
             Statement st = koneksi.createStatement()) {
            st.executeUpdate(SQL_BUAT_TABEL);
        } catch (SQLException e) {
            throw new PenyimpananException("Database tidak dapat dibuka: " + pathFile, e);
        }
    }

    @Override
    public void simpan(Pesanan pesanan) {
        String sql = "INSERT INTO pesanan (kode, nama_pemesan, tanggal_kunjungan, kategori, jumlah, total) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection koneksi = DriverManager.getConnection(url);
             PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, pesanan.getKode());
            ps.setString(2, pesanan.getNamaPemesan());
            ps.setString(3, pesanan.getTanggalKunjungan().toString());
            ps.setString(4, pesanan.getTiket().getNamaKategori());
            ps.setInt(5, pesanan.getJumlah());
            ps.setInt(6, pesanan.getTotal());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PenyimpananException("Pesanan gagal disimpan ke database.", e);
        }
    }

    @Override
    public boolean hapus(String kode) {
        try (Connection koneksi = DriverManager.getConnection(url);
             PreparedStatement ps = koneksi.prepareStatement("DELETE FROM pesanan WHERE kode = ?")) {
            ps.setString(1, kode);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PenyimpananException("Pesanan gagal dihapus dari database.", e);
        }
    }

    @Override
    public List<Pesanan> semua(List<HargaTiket> daftarKategori) {
        List<Pesanan> hasil = new ArrayList<>();
        String sql = "SELECT kode, nama_pemesan, tanggal_kunjungan, kategori, jumlah FROM pesanan ORDER BY rowid";
        try (Connection koneksi = DriverManager.getConnection(url);
             PreparedStatement ps = koneksi.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                HargaTiket tiket = cariKategori(daftarKategori, rs.getString("kategori"));
                if (tiket == null) {
                    continue; // kategori tidak dikenal lagi: baris dilewati, bukan membuat aplikasi gagal
                }
                // Total dihitung ulang oleh Pesanan lewat tiket.hitungHarga() (polymorphism).
                hasil.add(new Pesanan(rs.getString("kode"), rs.getString("nama_pemesan"),
                        LocalDate.parse(rs.getString("tanggal_kunjungan")), tiket, rs.getInt("jumlah")));
            }
        } catch (SQLException e) {
            throw new PenyimpananException("Pesanan gagal dibaca dari database.", e);
        }
        return hasil;
    }

    @Override
    public int nomorTerakhir() {
        // Kode berformat KBH-001: ambil angka setelah "KBH-" dan cari yang terbesar.
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTR(kode, 5) AS INTEGER)), 0) FROM pesanan";
        try (Connection koneksi = DriverManager.getConnection(url);
             PreparedStatement ps = koneksi.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new PenyimpananException("Nomor pesanan terakhir gagal dibaca.", e);
        }
    }

    @Override
    public String getNama() {
        return "SQLite";
    }

    private static HargaTiket cariKategori(List<HargaTiket> daftar, String nama) {
        for (HargaTiket t : daftar) {
            if (t.getNamaKategori().equals(nama)) {
                return t;
            }
        }
        return null;
    }
}