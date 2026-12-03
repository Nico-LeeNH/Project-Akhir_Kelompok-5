package frontend.theme;

import frontend.component.KomponenModern;
import frontend.component.RoundedPanel;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/** Warna, font, dan komponen kecil yang dipakai bersama oleh semua halaman agar tampilan seragam. */
public final class Tema {

    // Palet warna (tidak berubah dari versi sebelumnya)
    public static final Color HIJAU_TUA = new Color(0x1F4D2B);
    public static final Color HIJAU = new Color(0x1F4D2B); // aksen utama: hijau tua
    public static final Color HIJAU_MUDA = new Color(0xE8F3E4);
    public static final Color LATAR = new Color(0xFFFFFF); // latar halaman putih
    public static final Color GARIS = new Color(0xD5DED1);
    public static final Color TEKS_ABU = new Color(0x6B7A6B);
    public static final Color MERAH = new Color(0xC62828);
    public static final Color ORANYE = new Color(0xEF6C00);
    public static final Color KUNING = new Color(0xB38600);

    public static final Color PUTIH = Color.WHITE;
    /** Warna teks isi (abu gelap kehijauan, lebih lembut daripada hitam pekat). */
    public static final Color TEKS = new Color(0x26302A);
    /** Warna baris tabel yang terpilih (sama seperti sebelumnya). */
    public static final Color SELEKSI = new Color(0xCFE8CC);

    public static final String FONT = pilihFont();

    private Tema() {
        // Utility class: tidak perlu dibuat objeknya.
    }

    /** Memilih font modern yang tersedia di komputer; urutan: Segoe UI, Inter, dst. */
    private static String pilihFont() {
        Set<String> ada = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String f : new String[]{"Segoe UI", "Inter", "SF Pro Text", "Helvetica Neue", "Roboto",
                "Noto Sans", "DejaVu Sans"}) {
            if (ada.contains(f)) {
                return f;
            }
        }
        return Font.SANS_SERIF;
    }

    public static Font font(int gaya, int ukuran) {
        return new Font(FONT, gaya, ukuran);
    }

    /** Campuran dua warna. t = 0 menghasilkan a, t = 1 menghasilkan b. */
    public static Color campur(Color a, Color b, float t) {
        return new Color(
                Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
                Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    /** Kartu putih bersudut membulat dengan bayangan lembut dan judul di bagian atas. Isi di posisi CENTER. */
    public static JPanel kartu(String judul) {
        RoundedPanel kartu = new RoundedPanel(new BorderLayout(0, 14), 20, PUTIH, null, true);
        kartu.setBorder(BorderFactory.createEmptyBorder(
                RoundedPanel.PAD_ATAS + 20, RoundedPanel.PAD_SISI + 22,
                RoundedPanel.PAD_BAWAH + 20, RoundedPanel.PAD_SISI + 22));
        JLabel lbl = new JLabel(judul);
        lbl.setFont(font(Font.BOLD, 16));
        lbl.setForeground(HIJAU_TUA);
        kartu.add(lbl, BorderLayout.NORTH);
        return kartu;
    }

    /** Kotak ringkasan kecil: judul abu di atas, angka tebal di bawah. */
    public static JPanel statTile(String judul, JLabel nilai) {
        RoundedPanel tile = new RoundedPanel(new BorderLayout(0, 1), 16, PUTIH, null, true);
        tile.setBorder(BorderFactory.createEmptyBorder(
                RoundedPanel.PAD_ATAS + 9, RoundedPanel.PAD_SISI + 18,
                RoundedPanel.PAD_BAWAH + 9, RoundedPanel.PAD_SISI + 18));
        JLabel lbl = new JLabel(judul);
        lbl.setFont(font(Font.PLAIN, 12));
        lbl.setForeground(TEKS_ABU);
        nilai.setFont(font(Font.BOLD, 17));
        nilai.setForeground(HIJAU_TUA);
        tile.add(lbl, BorderLayout.NORTH);
        tile.add(nilai, BorderLayout.CENTER);
        return tile;
    }

    /** Label kecil abu-abu untuk nama kolom isian atau judul informasi. */
    public static JLabel labelKecil(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(font(Font.PLAIN, 12));
        l.setForeground(TEKS_ABU);
        return l;
    }

    /** Garis pemisah tipis setinggi 1 piksel. */
    public static JPanel pemisah() {
        JPanel p = new JPanel();
        p.setBackground(campur(GARIS, PUTIH, 0.35f));
        p.setPreferredSize(new Dimension(10, 1));
        p.setMinimumSize(new Dimension(10, 1));
        return p;
    }

    public static void gayaCombo(JComboBox<?> combo) {
        KomponenModern.gayaCombo(combo);
    }

    public static void gayaSpinner(JSpinner spinner) {
        KomponenModern.gayaSpinner(spinner);
    }

    /**
     * Memberi gaya modern pada tabel (tanpa garis tegak, baris lega, sorotan saat kursor lewat)
     * lalu membungkusnya dengan JScrollPane yang scrollbar-nya tipis.
     */
    public static JScrollPane gayaTabel(JTable t, int tinggiBaris) {
        t.setFont(font(Font.PLAIN, 13));
        t.setRowHeight(tinggiBaris);
        t.setFillsViewportHeight(true);
        t.setShowHorizontalLines(true);
        t.setShowVerticalLines(false);
        t.setGridColor(campur(GARIS, PUTIH, 0.45f));
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setBackground(PUTIH);
        t.setSelectionBackground(SELEKSI);
        t.setSelectionForeground(HIJAU_TUA);
        t.setFocusable(true);
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setResizingAllowed(false);
        t.getTableHeader().setPreferredSize(new Dimension(100, 38));
        t.getTableHeader().setBorder(null);

        // Sorotan baris saat kursor berada di atasnya (dibaca oleh TabelRenderer).
        t.putClientProperty("hoverRow", -1);
        MouseAdapter hover = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                aturHover(t, t.rowAtPoint(e.getPoint()));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                aturHover(t, -1);
            }
        };
        t.addMouseMotionListener(hover);
        t.addMouseListener(hover);

        // JTable memasang border bawaan saat ditampilkan; border itu diabaikan di sini.
        JScrollPane scroll = new JScrollPane(t) {
            private static final long serialVersionUID = 1L;

            @Override
            public void setBorder(javax.swing.border.Border b) {
                super.setBorder(null);
            }
        };
        KomponenModern.gayaScroll(scroll);
        return scroll;
    }

    private static void aturHover(JTable t, int baris) {
        Object lama = t.getClientProperty("hoverRow");
        if (!(lama instanceof Integer) || (Integer) lama != baris) {
            t.putClientProperty("hoverRow", baris);
            t.repaint();
        }
    }
}
