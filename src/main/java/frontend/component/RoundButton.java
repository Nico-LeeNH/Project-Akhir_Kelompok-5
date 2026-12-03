package frontend.component;

import frontend.theme.Tema;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Tombol datar bersudut membulat dengan efek saat disorot, ditekan, dan saat difokuskan keyboard. */
public class RoundButton extends JButton {

    private static final long serialVersionUID = 1L;

    private final Color warnaDasar;

    public RoundButton(String teks, Color latar, Color warnaTeks) {
        super(teks);
        this.warnaDasar = latar;
        setForeground(warnaTeks);
        setFont(Tema.font(Font.BOLD, 13));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        Color warna = warnaDasar;
        if (getModel().isPressed()) {
            warna = Tema.campur(warnaDasar, Color.BLACK, 0.18f);
        } else if (getModel().isRollover()) {
            warna = Tema.campur(warnaDasar, Color.BLACK, 0.08f);
        }
        g2.setColor(warna);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
        if (hasFocus()) { // cincin fokus tipis untuk pengguna keyboard
            g2.setColor(new Color(0x1F, 0x4D, 0x2B, 110));
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 12, 12);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
