package frontend;

import backend.controller.KatalogController;
import backend.controller.PemesananController;
import backend.repository.PesananMemoriRepository;
import backend.repository.PesananRepository;
import frontend.page.PanelKatalog;
import frontend.page.PanelPemesanan;
import frontend.page.PanelStatistik;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Titik masuk aplikasi Pemesanan Tiket Kebun Binatang.
 *
 * Urutan: pilih penyimpanan pesanan (memori), buat controller, lalu buka jendela.
 * GUI Swing selalu dibuat di Event Dispatch Thread lewat SwingUtilities.invokeLater.
 */
public class Main {

    public static void main(String[] args) {
        // Teks dihaluskan (anti-aliasing) agar huruf terlihat tajam dan modern.
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        // Controller hanya mengenal interface PesananRepository, bukan kelas penyimpanannya.
        PesananRepository penyimpanan = new PesananMemoriRepository();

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
}
