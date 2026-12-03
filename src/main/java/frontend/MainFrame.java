package frontend;

import javax.swing.JFrame;
import java.awt.Dimension;

/** Jendela aplikasi. Hanya membungkus {@link MainPanel}, yaitu isi tampilan yang sebenarnya. */
public class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    public MainFrame(MainPanel isi) {
        super("Pemesanan Tiket Kebun Binatang");
        setContentPane(isi);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1060, 640));
        pack();
        setLocationRelativeTo(null);
    }
}
