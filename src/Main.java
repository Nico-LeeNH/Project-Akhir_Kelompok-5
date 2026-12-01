import controller.PemesananController;
import view.MainFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Titik masuk aplikasi Pemesanan Tiket Kebun Binatang.
 * GUI Swing selalu dibuat di Event Dispatch Thread lewat SwingUtilities.invokeLater.
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Look and feel bawaan Java agar warna tombol tampil sama di semua OS.
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception e) {
                // Jika gagal, aplikasi tetap berjalan dengan tampilan bawaan.
            }
            new MainFrame(new PemesananController()).setVisible(true);
        });
    }
}
