package backend.repository;

import backend.model.HargaTiket;
import backend.model.Pesanan;

import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Penyimpanan pesanan di server MySQL/MariaDB, sehingga datanya bisa dilihat dan dikelola
 * lewat phpMyAdmin.
 *
 * Seperti {@link PesananSqliteRepository} dan {@link PesananMemoriRepository}, kelas ini
 * mengimplementasikan {@link PesananRepository}. Controller dan GUI tidak tahu data disimpan di mana
 * (INTERFACE + POLYMORPHISM). Semua nilai dari pengguna dikirim lewat PreparedStatement
 * agar aman dari SQL injection.
 *
 * Driver JDBC (MariaDB Connector/J) hanya dibutuhkan saat program berjalan, bukan saat kompilasi.
 */
public class PesananMySqlRepository implements PesananRepository {

    private static final int BATAS_WAKTU_KONEKSI_MS = 3000;

    private static final String SQL_BUAT_TABEL =
            "CREATE TABLE IF NOT EXISTS pesanan ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "kode VARCHAR(20) NOT NULL UNIQUE, "
                    + "nama_pemesan VARCHAR(100) NOT NULL, "
                    + "tanggal_kunjungan DATE NOT NULL, "
                    + "kategori VARCHAR(30) NOT NULL, "
                    + "jumlah INT NOT NULL, "
                    + "total INT NOT NULL, "
                    + "dibuat_pada TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";

    private final KonfigurasiDatabase konfigurasi;
    private final String urlDatabase;

    /**
     * Terhubung ke server, membuat database dan tabel jika belum ada.
     *
     * @throws PenyimpananException jika driver tidak ada, server tidak menyala, atau login ditolak
     */
    public PesananMySqlRepository(KonfigurasiDatabase konfigurasi) {
        this.konfigurasi = konfigurasi;
        // Nama database dipakai sebagai identifier SQL (tidak bisa memakai tanda tanya), jadi dibatasi.
        if (!konfigurasi.getNamaDatabase().matches("[A-Za-z0-9_]{1,64}")) {
            throw new PenyimpananException(
                    "Nama database hanya boleh huruf, angka, dan garis bawah (db.nama).", null);
        }
        try {
            Class.forName("org.mariadb.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new PenyimpananException(
                    "Driver MySQL/MariaDB tidak ditemukan. Pastikan lib/mariadb-java-client-*.jar ada di classpath.", e);
        }
        String urlServer = "jdbc:mariadb://" + konfigurasi.getHost() + ":" + konfigurasi.getPort()
                + "/?connectTimeout=" + BATAS_WAKTU_KONEKSI_MS;
        this.urlDatabase = "jdbc:mariadb://" + konfigurasi.getHost() + ":" + konfigurasi.getPort()
                + "/" + konfigurasi.getNamaDatabase() + "?connectTimeout=" + BATAS_WAKTU_KONEKSI_MS;
        try (Connection koneksi = DriverManager.getConnection(urlServer,
                konfigurasi.getPengguna(), konfigurasi.getKataSandi());
             Statement st = koneksi.createStatement()) {
            st.executeUpdate("CREATE DATABASE IF NOT EXISTS `" + konfigurasi.getNamaDatabase()
                    + "` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
        } catch (SQLException e) {
            throw new PenyimpananException("Tidak dapat terhubung ke server MySQL/MariaDB di "
                    + konfigurasi.getHost() + ":" + konfigurasi.getPort() + " (" + e.getMessage() + ")", e);
        }
        try (Connection koneksi = bukaKoneksi(); Statement st = koneksi.createStatement()) {
            st.executeUpdate(SQL_BUAT_TABEL);
        } catch (SQLException e) {
            throw new PenyimpananException("Tabel pesanan tidak dapat dibuat.", e);
        }
    }

    private Connection bukaKoneksi() throws SQLException {
        return DriverManager.getConnection(urlDatabase, konfigurasi.getPengguna(), konfigurasi.getKataSandi());
    }

    @Override
    public void simpan(Pesanan pesanan) {
        String sql = "INSERT INTO pesanan (kode, nama_pemesan, tanggal_kunjungan, kategori, jumlah, total) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection koneksi = bukaKoneksi(); PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, pesanan.getKode());
            ps.setString(2, pesanan.getNamaPemesan());
            ps.setDate(3, Date.valueOf(pesanan.getTanggalKunjungan()));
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
        try (Connection koneksi = bukaKoneksi();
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
        String sql = "SELECT kode, nama_pemesan, tanggal_kunjungan, kategori, jumlah FROM pesanan ORDER BY id";
        try (Connection koneksi = bukaKoneksi();
             PreparedStatement ps = koneksi.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                HargaTiket tiket = cariKategori(daftarKategori, rs.getString("kategori"));
                if (tiket == null) {
                    continue; // kategori tidak dikenal lagi: baris dilewati, bukan membuat aplikasi gagal
                }
                // Total dihitung ulang oleh Pesanan lewat tiket.hitungHarga() (polymorphism).
                hasil.add(new Pesanan(rs.getString("kode"), rs.getString("nama_pemesan"),
                        rs.getDate("tanggal_kunjungan").toLocalDate(), tiket, rs.getInt("jumlah")));
            }
        } catch (SQLException e) {
            throw new PenyimpananException("Pesanan gagal dibaca dari database.", e);
        }
        return hasil;
    }

    @Override
    public int nomorTerakhir() {
        // Kode berformat KBH-001: ambil angka setelah "KBH-" dan cari yang terbesar.
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(kode, 5) AS UNSIGNED)), 0) FROM pesanan";
        try (Connection koneksi = bukaKoneksi();
             PreparedStatement ps = koneksi.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new PenyimpananException("Nomor pesanan terakhir gagal dibaca.", e);
        }
    }

    @Override
    public String getNama() {
        return "MySQL";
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
