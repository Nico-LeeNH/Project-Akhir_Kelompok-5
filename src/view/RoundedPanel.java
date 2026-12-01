package view;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;

/** Panel dengan sudut membulat; dipakai sebagai "kartu" agar tampilan terasa bersih. */
public class RoundedPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final int lengkung;
    private final Color isi;
    private final Color garis;

    public RoundedPanel(LayoutManager layout, int lengkung, Color isi, Color garis) {
        super(layout);
        this.lengkung = lengkung;
        this.isi = isi;
        this.garis = garis;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(isi);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, lengkung, lengkung);
        if (garis != null) {
            g2.setColor(garis);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, lengkung, lengkung);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
