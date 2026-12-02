package view;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;

/** Warna, font, dan komponen kecil yang dipakai bersama oleh semua halaman agar tampilan seragam. */
public final class Tema {

    public static final Color HIJAU_TUA = new Color(0x1F4D2B);
    public static final Color HIJAU = new Color(0x2E7D32);
    public static final Color HIJAU_MUDA = new Color(0xE8F3E4);
    public static final Color LATAR = new Color(0xF4F7F2);
    public static final Color GARIS = new Color(0xD5DED1);
    public static final Color TEKS_ABU = new Color(0x6B7A6B);
    public static final Color MERAH = new Color(0xC62828);
    public static final Color ORANYE = new Color(0xEF6C00);
    public static final Color KUNING = new Color(0xB38600);

    public static final String FONT = "Segoe UI";

    private Tema() {
        // Utility class: tidak perlu dibuat objeknya.
    }

    public static Font font(int gaya, int ukuran) {
        return new Font(FONT, gaya, ukuran);
    }

    /** Kartu putih bersudut membulat dengan judul di bagian atas. Isi ditambahkan di posisi CENTER. */
    public static JPanel kartu(String judul) {
        RoundedPanel kartu = new RoundedPanel(new BorderLayout(0, 10), 18, Color.WHITE, GARIS);
        kartu.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        JLabel lbl = new JLabel(judul);
        lbl.setFont(font(Font.BOLD, 15));
        lbl.setForeground(HIJAU_TUA);
        kartu.add(lbl, BorderLayout.NORTH);
        return kartu;
    }
}
