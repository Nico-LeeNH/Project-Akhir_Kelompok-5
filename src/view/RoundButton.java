package view;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Tombol datar bersudut membulat dengan efek saat disorot dan ditekan. */
public class RoundButton extends JButton {

    private static final long serialVersionUID = 1L;

    private final Color warnaDasar;

    public RoundButton(String teks, Color latar, Color warnaTeks) {
        super(teks);
        this.warnaDasar = latar;
        setForeground(warnaTeks);
        setFont(new Font("Segoe UI", Font.BOLD, 13));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color warna = warnaDasar;
        if (getModel().isPressed()) {
            warna = warnaDasar.darker().darker();
        } else if (getModel().isRollover()) {
            warna = warnaDasar.darker();
        }
        g2.setColor(warna);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
        g2.dispose();
        super.paintComponent(g);
    }
}
