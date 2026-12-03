package backend.database;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * Pengatur koneksi ke database MySQL.
 *
 * Pengaturan (host, port, nama database, user, password) dibaca dari file
 * {@code config/database.properties}. Driver JDBC (mysql-connector-j-*.jar) harus ada di folder {@code lib}.
 */
public class KoneksiDB {

    public static final String BERKAS_KONFIGURASI = "config/database.properties";

    private final String host;
    private final String port;
    private final String namaDatabase;
    private final String user;
    private final String password;

    /** Membaca konfigurasi dari {@value #BERKAS_KONFIGURASI}; jika berkas tidak ada, dipakai nilai bawaan. */
    public KoneksiDB() {
        Properties p = new Properties();
        try (InputStream in = new FileInputStream(BERKAS_KONFIGURASI)) {
            p.load(in);
        } catch (IOException e) {
            // Berkas tidak ada: pakai nilai bawaan di bawah.
        }
        this.host = p.getProperty("db.host", "localhost");
        this.port = p.getProperty("db.port", "3306");
        this.namaDatabase = p.getProperty("db.nama", "kebun_binatang");
        this.user = p.getProperty("db.user", "root");
        this.password = p.getProperty("db.password", "");
        DriverManager.setLoginTimeout(3); // jangan menunggu lama jika MySQL tidak menyala
    }

    private static final String OPSI = "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta";

    /** Koneksi ke database aplikasi. Pemanggil wajib menutupnya (gunakan try-with-resources). */
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                "jdbc:mysql://" + host + ":" + port + "/" + namaDatabase + OPSI, user, password);
    }

    /**
     * Membuat database dan tabel jika belum ada, lalu memastikan koneksi berhasil.
     *
     * @throws SQLException jika MySQL tidak bisa dihubungi atau driver JDBC tidak ditemukan
     */
    public void siapkanDatabase() throws SQLException {
        try (Connection server = DriverManager.getConnection(
                "jdbc:mysql://" + host + ":" + port + "/" + OPSI, user, password);
             Statement st = server.createStatement()) {
            st.executeUpdate("CREATE DATABASE IF NOT EXISTS `" + namaDatabase + "`");
        }
        try (Connection c = getConnection(); Statement st = c.createStatement()) {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS pesanan ("
                    + "kode VARCHAR(10) NOT NULL PRIMARY KEY, "
                    + "nama_pemesan VARCHAR(50) NOT NULL, "
                    + "tanggal_kunjungan DATE NOT NULL, "
                    + "kategori VARCHAR(40) NOT NULL, "
                    + "jumlah INT NOT NULL, "
                    + "total INT NOT NULL, "
                    + "dibuat_pada TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP)");
        }
    }
}
