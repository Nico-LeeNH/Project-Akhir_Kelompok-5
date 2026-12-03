package frontend.component;

import frontend.theme.Tema;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;

/**
 * Panel dengan sudut membulat; warna isinya mengikuti setBackground(). Dipakai sebagai "kartu".
 * Jika bayangan diaktifkan, panel menyisakan sedikit ruang di tepinya untuk bayangan lembut;
 * karena itu border isi perlu ditambah dengan PAD_ATAS, PAD_SISI, dan PAD_BAWAH.
 */
public class RoundedPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    /** Ruang yang disisakan untuk bayangan (hanya terpakai jika bayangan aktif). */
    public static final int PAD_ATAS = 1;
    public static final int PAD_SISI = 3;
    public static final int PAD_BAWAH = 5;

    private final int lengkung;
    private final Color garis;
    private final boolean bayangan;

    public RoundedPanel(LayoutManager layout, int lengkung, Color isi, Color garis) {
        this(layout, lengkung, isi, garis, false);
    }

    public RoundedPanel(LayoutManager layout, int lengkung, Color isi, Color garis, boolean bayangan) {
        super(layout);
        this.lengkung = lengkung;
        setBackground(isi);
        this.garis = garis;
        this.bayangan = bayangan;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int x = 0;
        int y = 0;
        int w = getWidth() - 1;
        int h = getHeight() - 1;
        if (bayangan) {
            x = PAD_SISI;
            y = PAD_ATAS;
            w = getWidth() - 2 * PAD_SISI - 1;
            h = getHeight() - PAD_ATAS - PAD_BAWAH - 1;
            // Bayangan: tiga lapis tipis berwarna hijau tua, bergeser sedikit ke bawah.
            for (int i = 3; i >= 1; i--) {
                g2.setColor(new Color(0x1F, 0x4D, 0x2B, 9));
                g2.fillRoundRect(x - i, y - i + 2, w + 2 * i, h + 2 * i, lengkung + i * 2, lengkung + i * 2);
            }
        }
        g2.setColor(getBackground());
        g2.fillRoundRect(x, y, w, h, lengkung, lengkung);
        Color tepi = garis != null ? garis : (bayangan ? Tema.campur(Tema.GARIS, Tema.PUTIH, 0.55f) : null);
        if (tepi != null) {
            g2.setColor(tepi);
            g2.drawRoundRect(x, y, w, h, lengkung, lengkung);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
