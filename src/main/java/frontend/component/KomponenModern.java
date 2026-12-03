package frontend.component;

import frontend.theme.Tema;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JList;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicSpinnerUI;
import javax.swing.plaf.basic.ComboPopup;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

/**
 * Tampilan modern untuk komponen Swing bawaan yang paling terlihat "jadul":
 * combo box, spinner, dan scrollbar. Semuanya memakai palet warna dari {@link Tema}.
 */
public final class KomponenModern {

    private static final int LENGKUNG = 12;

    private KomponenModern() {
        // Utility class
    }

    /** Menggambar latar putih bersudut membulat dengan garis tepi (hijau tebal saat fokus). */
    static void kotakInput(Graphics2D g2, int w, int h, boolean fokus) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.setColor(Tema.PUTIH);
        g2.fillRoundRect(0, 0, w - 1, h - 1, LENGKUNG, LENGKUNG);
        if (fokus) {
            g2.setColor(Tema.HIJAU);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(1, 1, w - 3, h - 3, LENGKUNG - 1, LENGKUNG - 1);
        } else {
            g2.setColor(Tema.GARIS);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(0, 0, w - 1, h - 1, LENGKUNG, LENGKUNG);
        }
    }

    // ------------------------------------------------------------------
    // Combo box
    // ------------------------------------------------------------------

    public static void gayaCombo(JComboBox<?> combo) {
        combo.setUI(new ComboUI());
        combo.setOpaque(false);
        combo.setBorder(BorderFactory.createEmptyBorder());
        combo.setFont(Tema.font(Font.PLAIN, 14));
        combo.setForeground(Tema.TEKS);
        combo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        combo.setRenderer(new ItemRenderer());
        combo.setPreferredSize(new Dimension(100, 42));
        combo.setMinimumSize(new Dimension(100, 42));
        combo.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                combo.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                combo.repaint();
            }
        });
        combo.addPopupMenuListener(new PopupMenuListener() {
            @Override
            public void popupMenuWillBecomeVisible(PopupMenuEvent e) {
                combo.repaint();
            }

            @Override
            public void popupMenuWillBecomeInvisible(PopupMenuEvent e) {
                combo.repaint();
            }

            @Override
            public void popupMenuCanceled(PopupMenuEvent e) {
                combo.repaint();
            }
        });
    }

    /** Tampilan item: lega, dan item yang disorot berwarna hijau muda. */
    private static class ItemRenderer extends DefaultListCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean selected, boolean focus) {
            super.getListCellRendererComponent(list, value, index, false, false);
            setFont(Tema.font(Font.PLAIN, 14));
            setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
            if (index < 0) { // item yang tampil di kotak combo
                setOpaque(false);
                setForeground(Tema.TEKS);
            } else {
                setOpaque(true);
                setBackground(selected ? Tema.HIJAU_MUDA : Tema.PUTIH);
                setForeground(selected ? Tema.HIJAU_TUA : Tema.TEKS);
            }
            return this;
        }
    }

    private static class ComboUI extends BasicComboBoxUI {
        @Override
        protected JButton createArrowButton() {
            return new Panah(false);
        }

        @Override
        protected ComboPopup createPopup() {
            BasicComboPopup popup = (BasicComboPopup) super.createPopup();
            popup.setBorder(BorderFactory.createLineBorder(Tema.GARIS));
            return popup;
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
            // Latar digambar di paint(), jadi tidak perlu digambar lagi di sini.
        }

        @Override
        public void paint(Graphics g, JComponent c) {
            Graphics2D g2 = (Graphics2D) g.create();
            kotakInput(g2, c.getWidth(), c.getHeight(), comboBox.hasFocus() || comboBox.isPopupVisible());
            g2.dispose();
            super.paint(g, c);
        }
    }

    // ------------------------------------------------------------------
    // Spinner
    // ------------------------------------------------------------------

    public static void gayaSpinner(JSpinner spinner) {
        spinner.setUI(new SpinnerUI());
        spinner.setOpaque(false);
        spinner.setBorder(BorderFactory.createEmptyBorder());
        spinner.setPreferredSize(new Dimension(100, 42));
        spinner.setMinimumSize(new Dimension(100, 42));

        JSpinner.DefaultEditor editor = (JSpinner.DefaultEditor) spinner.getEditor();
        editor.setOpaque(false);
        editor.setBorder(BorderFactory.createEmptyBorder());
        JTextField tf = editor.getTextField();
        tf.setOpaque(false);
        tf.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 0));
        tf.setFont(Tema.font(Font.PLAIN, 14));
        tf.setForeground(Tema.TEKS);
        tf.setCaretColor(Tema.HIJAU_TUA);
        tf.setSelectionColor(Tema.SELEKSI);
        tf.setSelectedTextColor(Tema.HIJAU_TUA);
        tf.setHorizontalAlignment(JTextField.LEFT);
        tf.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                spinner.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                spinner.repaint();
            }
        });
    }

    private static class SpinnerUI extends BasicSpinnerUI {
        @Override
        protected Component createNextButton() {
            JButton b = new Panah(true);
            b.setName("Spinner.nextButton");
            installNextButtonListeners(b);
            return b;
        }

        @Override
        protected Component createPreviousButton() {
            JButton b = new Panah(false);
            b.setName("Spinner.previousButton");
            installPreviousButtonListeners(b);
            return b;
        }

        @Override
        public void paint(Graphics g, JComponent c) {
            Graphics2D g2 = (Graphics2D) g.create();
            Component editor = spinner.getEditor();
            boolean fokus = editor instanceof JSpinner.DefaultEditor
                    && ((JSpinner.DefaultEditor) editor).getTextField().hasFocus();
            kotakInput(g2, c.getWidth(), c.getHeight(), fokus);
            g2.dispose();
            super.paint(g, c);
        }
    }

    /** Tombol panah kecil (chevron) tanpa latar, dipakai pada combo box dan spinner. */
    private static class Panah extends JButton {
        private static final long serialVersionUID = 1L;
        private final boolean ke_atas;

        Panah(boolean keAtas) {
            this.ke_atas = keAtas;
            setBorder(BorderFactory.createEmptyBorder());
            setContentAreaFilled(false);
            setFocusPainted(false);
            setFocusable(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(36, 20));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.setColor(getModel().isRollover() ? Tema.HIJAU : Tema.TEKS_ABU);
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int cx = getWidth() / 2;
            int cy = getHeight() / 2;
            if (ke_atas) {
                g2.drawLine(cx - 4, cy + 2, cx, cy - 2);
                g2.drawLine(cx, cy - 2, cx + 4, cy + 2);
            } else {
                g2.drawLine(cx - 4, cy - 2, cx, cy + 2);
                g2.drawLine(cx, cy + 2, cx + 4, cy - 2);
            }
            g2.dispose();
        }
    }

    // ------------------------------------------------------------------
    // Scrollbar
    // ------------------------------------------------------------------

    /** Menghapus border JScrollPane dan memakai scrollbar tipis yang membulat. */
    public static void gayaScroll(JScrollPane scroll) {
        scroll.setBorder(null);
        scroll.setViewportBorder(null);
        scroll.setBackground(Tema.PUTIH);
        scroll.getViewport().setBackground(Tema.PUTIH);
        JScrollBar v = scroll.getVerticalScrollBar();
        v.setUI(new ScrollUI());
        v.setPreferredSize(new Dimension(10, 0));
        v.setUnitIncrement(16);
        v.setOpaque(false);
        JScrollBar h = scroll.getHorizontalScrollBar();
        h.setUI(new ScrollUI());
        h.setPreferredSize(new Dimension(0, 10));
        h.setUnitIncrement(16);
        h.setOpaque(false);
        javax.swing.JPanel sudut = new javax.swing.JPanel();
        sudut.setBackground(Tema.PUTIH);
        scroll.setCorner(JScrollPane.UPPER_RIGHT_CORNER, sudut);
    }

    private static class ScrollUI extends BasicScrollBarUI {
        @Override
        protected JButton createDecreaseButton(int orientation) {
            return tombolKosong();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return tombolKosong();
        }

        private static JButton tombolKosong() {
            JButton b = new JButton();
            Dimension nol = new Dimension(0, 0);
            b.setPreferredSize(nol);
            b.setMinimumSize(nol);
            b.setMaximumSize(nol);
            return b;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle bounds) {
            // Jalur dibiarkan transparan.
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            boolean aktif = isThumbRollover() || isDragging;
            g2.setColor(Tema.campur(Tema.GARIS, Tema.TEKS_ABU, aktif ? 0.7f : 0.35f));
            boolean tegak = scrollbar.getOrientation() == JScrollBar.VERTICAL;
            int x = tegak ? r.x + 2 : r.x;
            int y = tegak ? r.y : r.y + 2;
            int w = tegak ? r.width - 4 : r.width;
            int h = tegak ? r.height : r.height - 4;
            g2.fillRoundRect(x, y, w, h, 8, 8);
            g2.dispose();
        }
    }
}
