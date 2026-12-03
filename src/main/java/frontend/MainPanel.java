package frontend;

import frontend.component.RoundedPanel;
import frontend.page.PanelKatalog;
import frontend.page.PanelPemesanan;
import frontend.page.PanelStatistik;

import frontend.page.PanelKatalog;
import frontend.page.PanelPemesanan;
import frontend.page.PanelStatistik;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

import static frontend.theme.Tema.*;

/**
 * Kerangka utama aplikasi: header dengan logo dan menu navigasi, dan area isi yang berganti halaman
 * memakai CardLayout. Setiap halaman adalah panel tersendiri (Pemesanan, Katalog Satwa, Statistik).
 */
public class MainPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    public static final String HALAMAN_PEMESANAN = "pemesanan";
    public static final String HALAMAN_KATALOG = "katalog";
    public static final String HALAMAN_STATISTIK = "statistik";

    private final CardLayout susunan = new CardLayout();
    private final JPanel area = new JPanel(susunan);
    private final PanelStatistik statistik;
    private final JToggleButton tabPemesanan = new TabButton("Pemesanan");
    private final JToggleButton tabKatalog = new TabButton("Katalog Satwa");
    private final JToggleButton tabStatistik = new TabButton("Statistik");

    public MainPanel(PanelPemesanan pemesanan, PanelKatalog katalog, PanelStatistik statistik) {
        super(new BorderLayout());
        this.statistik = statistik;
        setBackground(LATAR);

        area.setOpaque(false);
        area.add(pemesanan, HALAMAN_PEMESANAN);
        area.add(katalog, HALAMAN_KATALOG);
        area.add(statistik, HALAMAN_STATISTIK);

        ButtonGroup grup = new ButtonGroup();
        grup.add(tabPemesanan);
        grup.add(tabKatalog);
        grup.add(tabStatistik);
        tabPemesanan.addActionListener(e -> tampilkan(HALAMAN_PEMESANAN));
        tabKatalog.addActionListener(e -> tampilkan(HALAMAN_KATALOG));
        tabStatistik.addActionListener(e -> tampilkan(HALAMAN_STATISTIK));

        add(buatHeader(), BorderLayout.NORTH);
        add(area, BorderLayout.CENTER);
        tampilkan(HALAMAN_PEMESANAN);
    }

    /** Berpindah ke halaman yang dimaksud. Halaman statistik selalu dibaca ulang datanya. */
    public void tampilkan(String halaman) {
        susunan.show(area, halaman);
        tabPemesanan.setSelected(HALAMAN_PEMESANAN.equals(halaman));
        tabKatalog.setSelected(HALAMAN_KATALOG.equals(halaman));
        tabStatistik.setSelected(HALAMAN_STATISTIK.equals(halaman));
        if (HALAMAN_STATISTIK.equals(halaman)) {
            statistik.perbarui();
        }
    }

    private JPanel buatHeader() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBackground(HIJAU_TUA);
        header.setBorder(BorderFactory.createEmptyBorder(18, 32, 18, 32));

        // Kiri: logo + judul
        JLabel judul = new JLabel("Tiket Kebun Binatang");
        judul.setForeground(Color.WHITE);
        judul.setFont(font(Font.BOLD, 21));
        judul.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel subjudul = new JLabel("Pesan tiket, kenali satwa, dan pantau penjualan dalam satu aplikasi");
        subjudul.setForeground(new Color(0xB9D8BD));
        subjudul.setFont(font(Font.PLAIN, 13));
        subjudul.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        teks.add(Box.createVerticalGlue());
        teks.add(judul);
        teks.add(Box.createVerticalStrut(2));
        teks.add(subjudul);
        teks.add(Box.createVerticalGlue());

        JPanel kiri = new JPanel(new BorderLayout(14, 0));
        kiri.setOpaque(false);
        kiri.add(new Logo(), BorderLayout.WEST);
        kiri.add(teks, BorderLayout.CENTER);

        // Kanan: menu berbentuk "segmented control"
        RoundedPanel menu = new RoundedPanel(new FlowLayout(FlowLayout.CENTER, 4, 4), 40,
                new Color(0x2A5E37), null);
        menu.add(tabPemesanan);
        menu.add(tabKatalog);
        menu.add(tabStatistik);
        JPanel kanan = new JPanel(new GridBagLayout());
        kanan.setOpaque(false);
        kanan.add(menu);

        header.add(kiri, BorderLayout.WEST);
        header.add(kanan, BorderLayout.EAST);
        return header;
    }

    /** Logo kecil berbentuk tiket di dalam kotak hijau. */
    private static class Logo extends JComponent {
        private static final long serialVersionUID = 1L;

        Logo() {
            setPreferredSize(new Dimension(44, 44));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, 44, 44, 14, 14);

            Area tiket = new Area(new RoundRectangle2D.Float(9, 13, 26, 18, 6, 6));
            tiket.subtract(new Area(new Ellipse2D.Float(5.5f, 19.5f, 7, 7)));
            tiket.subtract(new Area(new Ellipse2D.Float(31.5f, 19.5f, 7, 7)));
            g2.setColor(HIJAU_TUA);
            g2.fill(tiket);

            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f,
                    new float[]{2.2f, 2.2f}, 0f));
            g2.drawLine(26, 16, 26, 28);
            g2.dispose();
        }
    }

    /** Tombol menu berbentuk pil: putih saat aktif, transparan saat tidak. */
    private static class TabButton extends JToggleButton {
        private static final long serialVersionUID = 1L;

        TabButton(String teks) {
            super(teks);
            setFont(font(Font.BOLD, 13));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(9, 20, 9, 20));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (isSelected()) {
                g2.setColor(Color.WHITE);
                setForeground(HIJAU_TUA);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            } else {
                setForeground(new Color(0xE0F0E0));
                if (getModel().isRollover()) {
                    g2.setColor(new Color(0x3A6B47));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                }
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
