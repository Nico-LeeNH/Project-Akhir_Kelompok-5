package backend.repository;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Pengaturan koneksi ke server MySQL/MariaDB (misalnya dari XAMPP).
 *
 * Nilai dibaca dari file database.properties di folder project. Jika file tidak ada,
 * dipakai nilai bawaan XAMPP: server localhost:3306, pengguna root, tanpa kata sandi.
 */
public final class KonfigurasiDatabase {

    private final String host;
    private final int port;
    private final String namaDatabase;
    private final String pengguna;
    private final String kataSandi;

    public KonfigurasiDatabase(String host, int port, String namaDatabase, String pengguna, String kataSandi) {
        this.host = host;
        this.port = port;
        this.namaDatabase = namaDatabase;
        this.pengguna = pengguna;
        this.kataSandi = kataSandi;
    }

    /** Membaca database.properties; nilai yang tidak ada memakai nilai bawaan XAMPP. */
    public static KonfigurasiDatabase muat() {
        Properties p = new Properties();
        File file = new File("database.properties");
        if (file.isFile()) {
            try (InputStream in = new FileInputStream(file)) {
                p.load(in);
            } catch (IOException e) {
                throw new PenyimpananException("File database.properties tidak dapat dibaca.", e);
            }
        }
        int port;
        try {
            port = Integer.parseInt(p.getProperty("db.port", "3306").trim());
        } catch (NumberFormatException e) {
            throw new PenyimpananException("db.port di database.properties harus berupa angka.", e);
        }
        return new KonfigurasiDatabase(
                p.getProperty("db.host", "localhost").trim(),
                port,
                p.getProperty("db.nama", "kebun_binatang").trim(),
                p.getProperty("db.user", "root").trim(),
                p.getProperty("db.password", ""));
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }

    public String getNamaDatabase() {
        return namaDatabase;
    }

    public String getPengguna() {
        return pengguna;
    }

    public String getKataSandi() {
        return kataSandi;
    }
}
