package view;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import static view.Tema.*;

/**
 * Kerangka utama aplikasi: header dengan menu navigasi, dan area isi yang berganti halaman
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
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(HIJAU_TUA);
        header.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));

        JPanel judulPanel = new JPanel();
        judulPanel.setOpaque(false);
        judulPanel.setLayout(new BoxLayout(judulPanel, BoxLayout.Y_AXIS));
        JLabel judul = new JLabel("Tiket Kebun Binatang");
        judul.setForeground(Color.WHITE);
        judul.setFont(font(Font.BOLD, 24));
        judul.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel subjudul = new JLabel("Pesan tiket, kenali satwa, dan pantau penjualan dalam satu aplikasi");
        subjudul.setForeground(new Color(0xB9D8BD));
        subjudul.setFont(font(Font.PLAIN, 13));
        subjudul.setAlignmentX(Component.LEFT_ALIGNMENT);
        judulPanel.add(judul);
        judulPanel.add(Box.createVerticalStrut(2));
        judulPanel.add(subjudul);

        JPanel menu = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 8));
        menu.setOpaque(false);
        menu.add(tabPemesanan);
        menu.add(tabKatalog);
        menu.add(tabStatistik);

        header.add(judulPanel, BorderLayout.WEST);
        header.add(menu, BorderLayout.EAST);
        return header;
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
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (isSelected()) {
                g2.setColor(Color.WHITE);
                setForeground(HIJAU_TUA);
            } else {
                g2.setColor(getModel().isRollover() ? new Color(0x3A6B47) : new Color(0x2A5E37));
                setForeground(new Color(0xE0F0E0));
            }
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
