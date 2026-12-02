import controller.KatalogController;
import controller.PemesananController;
import view.MainFrame;
import view.MainPanel;
import view.PanelKatalog;
import view.PanelPemesanan;
import view.PanelStatistik;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Titik masuk aplikasi Pemesanan Tiket Kebun Binatang.
 * GUI Swing selalu dibuat di Event Dispatch Thread lewat SwingUtilities.invokeLater.
 */
public class Main {

    public static void main(String[] args) {
        // Teks dihaluskan (anti-aliasing) agar huruf terlihat tajam dan modern.
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(() -> {
            try {
                // Look and feel bawaan Java agar warna tombol tampil sama di semua OS.
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception e) {
                // Jika gagal, aplikasi tetap berjalan dengan tampilan bawaan.
            }
            PemesananController pemesanan = new PemesananController();
            KatalogController katalog = new KatalogController();
            MainPanel isi = new MainPanel(new PanelPemesanan(pemesanan), new PanelKatalog(katalog),
                    new PanelStatistik(pemesanan));
            new MainFrame(isi).setVisible(true);
        });
    }
}