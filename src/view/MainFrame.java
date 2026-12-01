package view;

import controller.PemesananController;

import javax.swing.JFrame;
import java.awt.Dimension;

/**
 * Jendela aplikasi. Hanya membungkus {@link MainPanel}, yaitu isi tampilan yang sebenarnya.
 */
public class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    public MainFrame(PemesananController controller) {
        super("Pemesanan Tiket Kebun Binatang");
        setContentPane(new MainPanel(controller));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1060, 600));
        pack();
        setLocationRelativeTo(null);
    }
}
