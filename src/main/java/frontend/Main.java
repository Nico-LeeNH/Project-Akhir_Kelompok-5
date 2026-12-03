package frontend;

import backend.controller.KatalogController;
import backend.controller.PemesananController;
import backend.database.KoneksiDB;
import backend.database.PesananDatabaseRepository;
import backend.database.PesananMemoriRepository;
import backend.database.PesananRepository;
import frontend.component.DialogModern;
import frontend.page.PanelKatalog;
import frontend.page.PanelPemesanan;
import frontend.page.PanelStatistik;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.sql.SQLException;

/**
 * Titik masuk aplikasi Pemesanan Tiket Kebun Binatang.
 *
 * Urutan: sambungkan database MySQL (jika gagal, pakai penyimpanan memori), buat controller,
 * lalu buka jendela. GUI Swing selalu dibuat di Event Dispatch Thread lewat SwingUtilities.invokeLater.
 */
public class Main {

    public static void main(String[] args) {
        // Teks dihaluskan (anti-aliasing) agar huruf terlihat tajam dan modern.
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        String masalahDatabase = null;
        PesananRepository repository;
        try {
            KoneksiDB koneksi = new KoneksiDB();
            koneksi.siapkanDatabase();
            repository = new PesananDatabaseRepository(koneksi);
        } catch (SQLException e) {
            repository = new PesananMemoriRepository();
            masalahDatabase = e.getMessage();
            System.err.println("Database tidak terhubung: " + masalahDatabase);
        }

        PesananRepository penyimpanan = repository;
        String pesanMasalah = masalahDatabase;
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
            MainFrame frame = new MainFrame(isi);
            frame.setTitle(frame.getTitle() + "  |  Penyimpanan: " + pemesanan.getNamaPenyimpanan());
            frame.setVisible(true);
            if (pesanMasalah != null) {
                DialogModern.tampil(frame, "Database Tidak Terhubung",
                        "<html>Aplikasi berjalan dengan penyimpanan sementara, jadi pesanan akan hilang "
                                + "saat aplikasi ditutup.<br><br>Pastikan MySQL menyala, pengaturan di "
                                + "<b>config/database.properties</b> benar, dan file mysql-connector-j "
                                + "ada di folder <b>lib</b>.</html>",
                        JOptionPane.WARNING_MESSAGE);
            }
        });
    }
}
