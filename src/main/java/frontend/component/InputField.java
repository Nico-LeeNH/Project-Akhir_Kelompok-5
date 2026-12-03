package frontend.component;

import frontend.theme.Tema;

import javax.swing.BorderFactory;
import javax.swing.JTextField;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

/** Kolom isian bersudut membulat dengan cincin hijau saat aktif dan teks petunjuk (placeholder). */
public class InputField extends JTextField {

    private static final long serialVersionUID = 1L;

    private final String petunjuk;

    public InputField(String petunjuk) {
        this.petunjuk = petunjuk;
        setOpaque(false);
        setFont(Tema.font(Font.PLAIN, 14));
        setForeground(Tema.TEKS);
        setCaretColor(Tema.HIJAU_TUA);
        setSelectionColor(Tema.SELEKSI);
        setSelectedTextColor(Tema.HIJAU_TUA);
        setBorder(BorderFactory.createEmptyBorder(11, 14, 11, 14));
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                repaint();
            }
        });
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(d.width, Math.max(d.height, 42));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        KomponenModern.kotakInput(g2, getWidth(), getHeight(), hasFocus());
        g2.dispose();

        super.paintComponent(g);

        if (petunjuk != null && getText().isEmpty()) {
            Graphics2D g3 = (Graphics2D) g.create();
            g3.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g3.setFont(getFont());
            g3.setColor(Tema.campur(Tema.TEKS_ABU, Tema.PUTIH, 0.35f));
            FontMetrics fm = g3.getFontMetrics();
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g3.drawString(petunjuk, getInsets().left, y);
            g3.dispose();
        }
    }
}
