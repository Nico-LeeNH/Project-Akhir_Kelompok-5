package view;

import controller.PemesananController;
import model.RingkasanKategori;
import util.FormatUtil;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;

import static view.Tema.*;

/**
 * Halaman 3: Statistik Penjualan. Menampilkan tiket terjual dan pendapatan tiap kategori
 * dalam bentuk tabel dan grafik batang. Data dibaca dari {@link PemesananController}
 * setiap kali halaman ditampilkan lewat {@link #perbarui()}.
 */
public class PanelStatistik extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final String[] KOLOM = {"Kategori", "Pesanan", "Tiket", "Pendapatan", "Porsi"};

    private final transient PemesananController controller;
    private final DefaultTableModel modelTabel;
    private final JTable tabel;
    private final GrafikBatang grafik = new GrafikBatang();
    private final JLabel lblTerlaris = new JLabel();
    private final JLabel lblTotal = new JLabel();

    public PanelStatistik(PemesananController controller) {
        super(new BorderLayout());
        this.controller = controller;
        modelTabel = new DefaultTableModel(KOLOM, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabel = new JTable(modelTabel);
        susunTampilan();
        perbarui();
    }

    private void susunTampilan() {
        setBackground(LATAR);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 14, 16));

        JPanel isi = new JPanel(new BorderLayout(14, 0));
        isi.setOpaque(false);
        isi.add(buatKartuTabel(), BorderLayout.WEST);
        isi.add(buatKartuGrafik(), BorderLayout.CENTER);

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        bawah.setOpaque(false);
        bawah.add(buatChip("Kategori terlaris", lblTerlaris));
        bawah.add(new JLabel("   "));
        bawah.add(buatChip("Total pendapatan", lblTotal));

        JPanel tengah = new JPanel(new BorderLayout(0, 14));
        tengah.setOpaque(false);
        tengah.add(isi, BorderLayout.CENTER);
        tengah.add(bawah, BorderLayout.SOUTH);
        add(tengah, BorderLayout.CENTER);
    }

    private JPanel buatKartuTabel() {
        JPanel kartu = Tema.kartu("Ringkasan per Kategori");
        kartu.setPreferredSize(new Dimension(540, 0));

        tabel.setFont(font(Font.PLAIN, 13));
        tabel.setRowHeight(34);
        tabel.setFillsViewportHeight(true);
        tabel.setShowGrid(false);
        tabel.setIntercellSpacing(new Dimension(0, 0));
        tabel.getTableHeader().setReorderingAllowed(false);
        tabel.getTableHeader().setPreferredSize(new Dimension(100, 34));
        tabel.getTableHeader().setDefaultRenderer(new TabelRenderer(true, 1));
        TabelRenderer kiri = new TabelRenderer(false, Integer.MAX_VALUE);
        TabelRenderer kanan = new TabelRenderer(false, Integer.MAX_VALUE);
        kanan.setHorizontalAlignment(SwingConstants.RIGHT);
        for (int i = 0; i < KOLOM.length; i++) {
            tabel.getColumnModel().getColumn(i).setCellRenderer(i == 0 ? kiri : kanan);
        }
        int[] lebar = {150, 75, 65, 130, 70};
        for (int i = 0; i < lebar.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }
        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setColumnHeaderView(tabel.getTableHeader());
        scroll.setBorder(BorderFactory.createLineBorder(GARIS));
        scroll.getViewport().setBackground(Color.WHITE);
        kartu.add(scroll, BorderLayout.CENTER);
        return kartu;
    }

    private JPanel buatKartuGrafik() {
        JPanel kartu = Tema.kartu("Pendapatan per Kategori");
        grafik.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        kartu.add(grafik, BorderLayout.CENTER);
        return kartu;
    }

    private JPanel buatChip(String judul, JLabel nilai) {
        RoundedPanel chip = new RoundedPanel(new BorderLayout(10, 0), 14, Color.WHITE, GARIS);
        chip.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
        JLabel lbl = new JLabel(judul);
        lbl.setFont(font(Font.PLAIN, 12));
        lbl.setForeground(TEKS_ABU);
        nilai.setFont(font(Font.BOLD, 15));
        nilai.setForeground(HIJAU_TUA);
        chip.add(lbl, BorderLayout.WEST);
        chip.add(nilai, BorderLayout.CENTER);
        return chip;
    }

    /** Membaca ulang data penjualan dari controller dan menggambar ulang tabel serta grafik. */
    public void perbarui() {
        List<RingkasanKategori> data = controller.getRingkasanPerKategori();
        int totalPendapatan = controller.getTotalPendapatan();

        modelTabel.setRowCount(0);
        List<String> label = new ArrayList<>();
        List<Integer> nilai = new ArrayList<>();
        for (RingkasanKategori r : data) {
            int persen = totalPendapatan == 0 ? 0 : Math.round(100f * r.getPendapatan() / totalPendapatan);
            modelTabel.addRow(new Object[]{r.getNamaKategori(), r.getJumlahPesanan(), r.getJumlahTiket(),
                    FormatUtil.rupiah(r.getPendapatan()), persen + "%"});
            label.add(r.getNamaKategori());
            nilai.add(r.getPendapatan());
        }
        grafik.setData(label, nilai);

        RingkasanKategori terlaris = controller.getKategoriTerlaris();
        lblTerlaris.setText(terlaris == null ? "-"
                : terlaris.getNamaKategori() + " (" + terlaris.getJumlahTiket() + " tiket)");
        lblTotal.setText(FormatUtil.rupiah(totalPendapatan));
    }
}
