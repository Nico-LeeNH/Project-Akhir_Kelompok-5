package frontend.component;

import frontend.theme.Tema;

import backend.util.FormatUtil;

import javax.swing.JPanel;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

/** Grafik batang horizontal sederhana yang digambar dengan Graphics2D (tanpa library tambahan). */
public class GrafikBatang extends JPanel {

    private static final long serialVersionUID = 1L;

    private final List<String> label = new ArrayList<>();
    private final List<Integer> nilai = new ArrayList<>();

    public GrafikBatang() {
        setOpaque(false);
    }

    /** Mengganti data grafik. Panjang kedua daftar harus sama. */
    public void setData(List<String> labelBaru, List<Integer> nilaiBaru) {
        label.clear();
        label.addAll(labelBaru);
        nilai.clear();
        nilai.addAll(nilaiBaru);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int maks = 0;
        for (int n : nilai) {
            maks = Math.max(maks, n);
        }
        if (maks == 0) {
            g2.setColor(Tema.TEKS_ABU);
            g2.setFont(Tema.font(Font.PLAIN, 14));
            String teks = "Belum ada data penjualan.";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(teks, (getWidth() - fm.stringWidth(teks)) / 2, getHeight() / 2);
            g2.dispose();
            return;
        }

        Font fontLabel = Tema.font(Font.PLAIN, 13);
        Font fontNilai = Tema.font(Font.BOLD, 13);
        FontMetrics fl = g2.getFontMetrics(fontLabel);
        int lebarLabel = 0;
        for (String l : label) {
            lebarLabel = Math.max(lebarLabel, fl.stringWidth(l));
        }
        lebarLabel += 18;
        int lebarNilai = g2.getFontMetrics(fontNilai).stringWidth(FormatUtil.rupiah(maks)) + 18;
        int areaBatang = Math.max(40, getWidth() - lebarLabel - lebarNilai);

        int n = label.size();
        int tinggiBaris = Math.min(56, (getHeight() - 8) / Math.max(1, n));
        int tinggiBatang = Math.min(18, tinggiBaris - 16);
        for (int i = 0; i < n; i++) {
            int y = 4 + i * tinggiBaris + (tinggiBaris - tinggiBatang) / 2;
            int tengahTeks = y + (tinggiBatang + fl.getAscent() - fl.getDescent()) / 2;

            g2.setFont(fontLabel);
            g2.setColor(Tema.TEKS);
            g2.drawString(label.get(i), 0, tengahTeks);

            // Jalur latar berbentuk pil, lalu batang nilai di atasnya.
            int panjang = (int) ((long) areaBatang * nilai.get(i) / maks);
            g2.setColor(Tema.HIJAU_MUDA);
            g2.fillRoundRect(lebarLabel, y, areaBatang, tinggiBatang, tinggiBatang, tinggiBatang);
            if (panjang > 0) {
                g2.setColor(Tema.HIJAU);
                int p = Math.max(panjang, tinggiBatang);
                g2.fillRoundRect(lebarLabel, y, p, tinggiBatang, tinggiBatang, tinggiBatang);
            }
            g2.setFont(fontNilai);
            g2.setColor(Tema.HIJAU_TUA);
            g2.drawString(FormatUtil.rupiah(nilai.get(i)), lebarLabel + areaBatang + 12, tengahTeks);
        }
        g2.dispose();
    }
}
