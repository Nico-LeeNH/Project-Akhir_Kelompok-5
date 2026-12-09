package frontend;

import backend.controller.KatalogController;
import backend.controller.PemesananController;
import backend.repository.KonfigurasiDatabase;
import backend.repository.PenyimpananException;
import backend.repository.PesananMemoriRepository;
import backend.repository.PesananMySqlRepository;
import backend.repository.PesananRepository;
import backend.repository.PesananSqliteRepository;
import frontend.page.PanelKatalog;
import frontend.page.PanelPemesanan;
import frontend.page.PanelStatistik;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Titik masuk aplikasi Pemesanan Tiket Kebun Binatang.
 *
 * Urutan: pilih penyimpanan pesanan (MySQL, lalu SQLite, lalu memori sebagai cadangan terakhir),
 * buat controller, lalu buka jendela.
 * GUI Swing selalu dibuat di Event Dispatch Thread lewat SwingUtilities.invokeLater.
 */
public class Main {

    public static void main(String[] args) {
        // Teks dihaluskan (anti-aliasing) agar huruf terlihat tajam dan modern.
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        // Controller hanya mengenal interface PesananRepository, bukan kelas penyimpanannya.
        PesananRepository penyimpanan = bukaPenyimpanan();

        SwingUtilities.invokeLater(() -> {
            try {
                // Look and feel bawaan Java agar warna tombol tampil sama di semua OS.
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception e) {
                // Jika gagal, aplikasi tetap berjalan dengan tampilan bawaan.
            }
            PemesananController pemesanan = new PemesananController(penyimpanan);
            KatalogController katalog = new KatalogController();
            MainPanel isi = new MainPanel(new PanelPemesanan(pemesanan), new PanelKatalog(katalog),
                    new PanelStatistik(pemesanan));
            new MainFrame(isi).setVisible(true);
        });
    }

    /**
     * Memilih penyimpanan pesanan dengan urutan cadangan:
     * 1) MySQL/MariaDB (data bisa dilihat di phpMyAdmin), 2) SQLite (satu file), 3) memori.
     * Aplikasi tidak pernah crash karena database; paling buruk datanya hilang saat ditutup.
     */
    private static PesananRepository bukaPenyimpanan() {
        try {
            return new PesananMySqlRepository(KonfigurasiDatabase.muat());
        } catch (PenyimpananException e) {
            System.err.println("MySQL tidak dapat dipakai: " + e.getMessage());
        }
        try {
            return new PesananSqliteRepository("data/kebun_binatang.db");
        } catch (PenyimpananException e) {
            System.err.println("SQLite tidak dapat dipakai, beralih ke memori: " + e.getMessage());
            return new PesananMemoriRepository();
        }
    }
}