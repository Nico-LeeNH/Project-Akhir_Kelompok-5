package frontend.component;

import frontend.theme.Tema;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.ActionEvent;

/**
 * Pengganti JOptionPane dengan tampilan modern: ikon bulat berwarna, judul tebal, pesan,
 * dan tombol bersudut membulat. Jenis ikon mengikuti konstanta JOptionPane
 * (ERROR_MESSAGE, WARNING_MESSAGE, INFORMATION_MESSAGE) ditambah PLAIN_MESSAGE untuk "berhasil".
 */
public final class DialogModern {

    private static final int LEBAR_MIN = 420;
    private static final int LEBAR_TEKS = 300;

    private DialogModern() {
        // Utility class
    }

    /** Dialog pemberitahuan dengan satu tombol OK. */
    public static void tampil(Component induk, String judul, String pesan, int jenis) {
        JDialog d = buatDialog(induk, judul);
        RoundButton ok = new RoundButton("OK", Tema.HIJAU, Color.WHITE);
        ok.addActionListener(e -> d.dispose());
        susun(d, jenis, warnaJenis(jenis), judul, pesan, ok);
        d.getRootPane().setDefaultButton(ok);
        tutupDenganEsc(d, null);
        tampilkan(d, induk);
    }

    /** Dialog konfirmasi Ya/Batal. @return true jika pengguna menekan tombol Ya */
    public static boolean konfirmasi(Component induk, String judul, String pesan,
                                     String labelYa, Color warnaYa) {
        boolean[] hasil = {false};
        JDialog d = buatDialog(induk, judul);
        RoundButton batal = new RoundButton("Batal", new Color(0xECEFEA), new Color(0x37474F));
        RoundButton ya = new RoundButton(labelYa, warnaYa, Color.WHITE);
        batal.addActionListener(e -> d.dispose());
        ya.addActionListener(e -> {
            hasil[0] = true;
            d.dispose();
        });
        susun(d, JOptionPane.WARNING_MESSAGE, warnaYa, judul, pesan, batal, ya);
        d.getRootPane().setDefaultButton(batal);
        tutupDenganEsc(d, null);
        tampilkan(d, induk);
        return hasil[0];
    }

    // ------------------------------------------------------------------

    private static JDialog buatDialog(Component induk, String judul) {
        Window pemilik = induk == null ? null : SwingUtilities.getWindowAncestor(induk);
        JDialog d = new JDialog(pemilik, judul, Dialog.ModalityType.APPLICATION_MODAL);
        d.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        d.setResizable(false);
        return d;
    }

    private static void susun(JDialog d, int jenis, Color warna, String judul, String pesan,
                              RoundButton... tombol) {
        JLabel lblJudul = new JLabel(judul);
        lblJudul.setFont(Tema.font(Font.BOLD, 17));
        lblJudul.setForeground(Tema.HIJAU_TUA);
        lblJudul.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblPesan = new JLabel(bungkus(pesan));
        lblPesan.setFont(Tema.font(Font.PLAIN, 14));
        lblPesan.setForeground(Tema.TEKS);
        lblPesan.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        teks.add(Box.createVerticalStrut(3));
        teks.add(lblJudul);
        teks.add(Box.createVerticalStrut(8));
        teks.add(lblPesan);

        JPanel atas = new JPanel(new BorderLayout(18, 0));
        atas.setBackground(Tema.PUTIH);
        atas.setBorder(BorderFactory.createEmptyBorder(26, 28, 24, 28));
        JPanel kolomIkon = new JPanel(new BorderLayout());
        kolomIkon.setOpaque(false);
        kolomIkon.add(new Ikon(jenis, warna), BorderLayout.NORTH);
        atas.add(kolomIkon, BorderLayout.WEST);
        atas.add(teks, BorderLayout.CENTER);

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bawah.setBackground(Tema.LATAR);
        bawah.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.GARIS),
                BorderFactory.createEmptyBorder(14, 18, 14, 18)));
        for (RoundButton b : tombol) {
            bawah.add(b);
        }

        JPanel akar = new JPanel(new BorderLayout());
        akar.add(atas, BorderLayout.CENTER);
        akar.add(bawah, BorderLayout.SOUTH);
        d.setContentPane(akar);
    }

    private static void tampilkan(JDialog d, Component induk) {
        d.pack();
        d.setSize(Math.max(LEBAR_MIN, d.getWidth()), d.getHeight());
        d.setLocationRelativeTo(induk);
        d.setVisible(true);
    }

    private static void tutupDenganEsc(JDialog d, Runnable tambahan) {
        JComponent root = d.getRootPane();
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ESCAPE"), "tutup");
        root.getActionMap().put("tutup", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                if (tambahan != null) {
                    tambahan.run();
                }
                d.dispose();
            }
        });
    }

    /** Membungkus pesan agar teks panjang turun baris. Pesan HTML tetap dipertahankan. */
    private static String bungkus(String pesan) {
        String isi = pesan;
        if (isi.startsWith("<html>")) {
            isi = isi.substring(6);
            if (isi.endsWith("</html>")) {
                isi = isi.substring(0, isi.length() - 7);
            }
        } else {
            isi = isi.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        }
        return "<html><div style='width:" + LEBAR_TEKS + "px'>" + isi + "</div></html>";
    }

    private static Color warnaJenis(int jenis) {
        switch (jenis) {
            case JOptionPane.ERROR_MESSAGE:
                return Tema.MERAH;
            case JOptionPane.WARNING_MESSAGE:
                return Tema.ORANYE;
            default:
                return Tema.HIJAU;
        }
    }

    /** Ikon bulat berwarna: centang (berhasil), silang (galat), seru (peringatan), atau "i" (info). */
    private static class Ikon extends JComponent {
        private static final long serialVersionUID = 1L;
        private final int jenis;
        private final Color warna;

        Ikon(int jenis, Color warna) {
            this.jenis = jenis;
            this.warna = warna;
            setPreferredSize(new Dimension(48, 48));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.setColor(Tema.campur(warna, Color.WHITE, 0.86f));
            g2.fillOval(0, 0, 47, 47);
            g2.setColor(warna);
            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            switch (jenis) {
                case JOptionPane.PLAIN_MESSAGE: // berhasil
                    g2.drawPolyline(new int[]{15, 21, 33}, new int[]{25, 31, 17}, 3);
                    break;
                case JOptionPane.ERROR_MESSAGE:
                    g2.drawLine(17, 17, 30, 30);
                    g2.drawLine(30, 17, 17, 30);
                    break;
                case JOptionPane.INFORMATION_MESSAGE:
                    g2.fillOval(21, 13, 5, 5);
                    g2.drawLine(23, 22, 23, 33);
                    break;
                default: // peringatan / konfirmasi
                    g2.drawLine(23, 14, 23, 27);
                    g2.fillOval(21, 31, 5, 5);
                    break;
            }
            g2.dispose();
        }
    }
}
