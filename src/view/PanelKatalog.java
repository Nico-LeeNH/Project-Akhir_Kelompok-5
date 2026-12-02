package view;

import controller.KatalogController;
import model.Satwa;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

import static view.Tema.*;

/**
 * Halaman 2: Katalog Satwa. Pengguna dapat mencari dan memfilter satwa, lalu melihat detailnya.
 *
 * Daftar satwa bertipe abstract class {@link Satwa}. Saat detail ditampilkan, method
 * getKelompok(), getCiriKelompok(), dan getJadwalMakan() memberi hasil berbeda tergantung
 * objek sebenarnya (Mamalia, Burung, atau Reptil): inilah POLYMORPHISM pada halaman ini.
 */
public class PanelKatalog extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final String[] KOLOM = {"Nama", "Kelompok", "Status Konservasi"};

    private final transient KatalogController controller;

    private final JTextField txtCari = new JTextField();
    private final JComboBox<String> cmbKelompok = new JComboBox<>();
    private final DefaultTableModel modelTabel;
    private final JTable tabel;
    private final JLabel lblJumlah = new JLabel();

    private final JLabel lblNama = new JLabel();
    private final JLabel lblLatin = new JLabel();
    private final JLabel lblKelompok = new JLabel();
    private final JLabel lblStatus = new JLabel();
    private final JLabel lblAsal = new JLabel();
    private final JLabel lblHabitat = new JLabel();
    private final JLabel lblMakanan = new JLabel();
    private final JLabel lblCiri = new JLabel();
    private final JLabel lblJadwal = new JLabel();
    private RoundedPanel chipStatus;

    private transient List<Satwa> tampil = List.of();

    public PanelKatalog(KatalogController controller) {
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

        for (String k : controller.getDaftarKelompok()) {
            cmbKelompok.addItem(k);
        }
        susunTampilan();
        pasangAksi();
        terapkanFilter();
    }

    // ------------------------------------------------------------------
    // Tampilan
    // ------------------------------------------------------------------

    private void susunTampilan() {
        setBackground(LATAR);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 14, 16));
        JPanel isi = new JPanel(new BorderLayout(14, 0));
        isi.setOpaque(false);
        isi.add(buatKartuDaftar(), BorderLayout.WEST);
        isi.add(buatKartuDetail(), BorderLayout.CENTER);
        add(isi, BorderLayout.CENTER);
    }

    private JPanel buatKartuDaftar() {
        JPanel kartu = Tema.kartu("Daftar Satwa");
        kartu.setPreferredSize(new Dimension(520, 0));

        txtCari.setFont(font(Font.PLAIN, 14));
        txtCari.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GARIS), BorderFactory.createEmptyBorder(7, 9, 7, 9)));
        cmbKelompok.setFont(font(Font.PLAIN, 13));
        cmbKelompok.setBackground(Color.WHITE);

        JPanel filter = new JPanel(new GridBagLayout());
        filter.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridy = 0;
        c.weightx = 1;
        c.gridx = 0;
        filter.add(labelKecil("Cari nama, nama latin, atau habitat"), c);
        c.gridx = 1;
        c.weightx = 0;
        c.insets = new Insets(0, 10, 0, 0);
        filter.add(labelKecil("Kelompok"), c);
        c.gridy = 1;
        c.gridx = 0;
        c.weightx = 1;
        c.insets = new Insets(3, 0, 0, 0);
        filter.add(txtCari, c);
        c.gridx = 1;
        c.weightx = 0;
        c.insets = new Insets(3, 10, 0, 0);
        cmbKelompok.setPreferredSize(new Dimension(130, 36));
        filter.add(cmbKelompok, c);

        tabel.setFont(font(Font.PLAIN, 13));
        tabel.setRowHeight(32);
        tabel.setFillsViewportHeight(true);
        tabel.setShowGrid(false);
        tabel.setIntercellSpacing(new Dimension(0, 0));
        tabel.setSelectionBackground(new Color(0xCFE8CC));
        tabel.setSelectionForeground(Color.BLACK);
        tabel.getTableHeader().setReorderingAllowed(false);
        tabel.getTableHeader().setPreferredSize(new Dimension(100, 34));
        tabel.getTableHeader().setDefaultRenderer(new TabelRenderer(true, Integer.MAX_VALUE));
        TabelRenderer sel = new TabelRenderer(false, Integer.MAX_VALUE);
        for (int i = 0; i < KOLOM.length; i++) {
            tabel.getColumnModel().getColumn(i).setCellRenderer(sel);
        }
        tabel.getColumnModel().getColumn(0).setPreferredWidth(190);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(90);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(140);

        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setColumnHeaderView(tabel.getTableHeader());
        scroll.setBorder(BorderFactory.createLineBorder(GARIS));
        scroll.getViewport().setBackground(Color.WHITE);

        lblJumlah.setFont(font(Font.PLAIN, 12));
        lblJumlah.setForeground(TEKS_ABU);

        JPanel isi = new JPanel(new BorderLayout(0, 10));
        isi.setOpaque(false);
        isi.add(filter, BorderLayout.NORTH);
        isi.add(scroll, BorderLayout.CENTER);
        isi.add(lblJumlah, BorderLayout.SOUTH);
        kartu.add(isi, BorderLayout.CENTER);
        return kartu;
    }

    private JPanel buatKartuDetail() {
        JPanel kartu = Tema.kartu("Detail Satwa");

        lblNama.setFont(font(Font.BOLD, 26));
        lblNama.setForeground(HIJAU_TUA);
        lblLatin.setFont(font(Font.ITALIC, 14));
        lblLatin.setForeground(TEKS_ABU);

        RoundedPanel chipKelompok = chip(lblKelompok, HIJAU_MUDA, HIJAU_TUA);
        chipStatus = chip(lblStatus, HIJAU_MUDA, HIJAU_TUA);
        JPanel baris = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));
        baris.setOpaque(false);
        baris.add(chipKelompok);
        baris.add(chipStatus);

        JPanel kolom = new JPanel(new GridBagLayout());
        kolom.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.NORTHWEST;
        int y = 0;
        c.gridy = y++;
        kolom.add(lblNama, c);
        c.gridy = y++;
        kolom.add(lblLatin, c);
        c.gridy = y++;
        c.insets = new Insets(10, 0, 6, 0);
        kolom.add(baris, c);
        y = tambahInfo(kolom, c, y, "Asal", lblAsal);
        y = tambahInfo(kolom, c, y, "Habitat", lblHabitat);
        y = tambahInfo(kolom, c, y, "Makanan", lblMakanan);
        y = tambahInfo(kolom, c, y, "Ciri kelompok", lblCiri);
        y = tambahInfo(kolom, c, y, "Jadwal makan (contoh)", lblJadwal);
        c.gridy = y;
        c.weighty = 1;
        kolom.add(Box.createGlue(), c);

        kartu.add(kolom, BorderLayout.CENTER);
        return kartu;
    }

    private int tambahInfo(JPanel panel, GridBagConstraints c, int y, String judul, JLabel nilai) {
        c.weighty = 0;
        c.gridy = y;
        c.insets = new Insets(12, 0, 2, 0);
        panel.add(labelKecil(judul), c);
        nilai.setFont(font(Font.PLAIN, 14));
        nilai.setVerticalAlignment(SwingConstants.TOP);
        c.gridy = y + 1;
        c.insets = new Insets(0, 0, 0, 0);
        panel.add(nilai, c);
        return y + 2;
    }

    private JLabel labelKecil(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(font(Font.PLAIN, 12));
        l.setForeground(TEKS_ABU);
        return l;
    }

    private RoundedPanel chip(JLabel isi, Color latar, Color teks) {
        RoundedPanel p = new RoundedPanel(new BorderLayout(), 14, latar, null);
        p.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        isi.setFont(font(Font.BOLD, 12));
        isi.setForeground(teks);
        p.add(isi, BorderLayout.CENTER);
        return p;
    }

    // ------------------------------------------------------------------
    // Aksi
    // ------------------------------------------------------------------

    private void pasangAksi() {
        DocumentListener dl = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                terapkanFilter();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                terapkanFilter();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                terapkanFilter();
            }
        };
        txtCari.getDocument().addDocumentListener(dl);
        cmbKelompok.addActionListener(e -> terapkanFilter());
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                tampilkanDetail();
            }
        });
    }

    /** Mengisi ulang tabel sesuai kata kunci dan kelompok yang dipilih. */
    private void terapkanFilter() {
        tampil = controller.cari(txtCari.getText(), (String) cmbKelompok.getSelectedItem());
        modelTabel.setRowCount(0);
        for (Satwa s : tampil) {
            modelTabel.addRow(new Object[]{s.getNama(), s.getKelompok(), s.getStatusKonservasi()});
        }
        lblJumlah.setText("Menampilkan " + tampil.size() + " dari " + controller.getDaftar().size() + " satwa");
        if (tampil.isEmpty()) {
            tampilkanDetail();
        } else {
            tabel.setRowSelectionInterval(0, 0);
        }
    }

    private void tampilkanDetail() {
        int baris = tabel.getSelectedRow();
        if (baris < 0 || baris >= tampil.size()) {
            lblNama.setText("Tidak ada satwa");
            lblLatin.setText("Ubah kata kunci atau kelompok pencarian.");
            for (JLabel l : new JLabel[]{lblKelompok, lblStatus, lblAsal, lblHabitat, lblMakanan, lblCiri, lblJadwal}) {
                l.setText(" ");
            }
            return;
        }
        // POLYMORPHISM: tipe referensi Satwa, perilaku mengikuti objek (Mamalia / Burung / Reptil).
        Satwa s = tampil.get(baris);
        lblNama.setText(s.getNama());
        lblLatin.setText(s.getNamaLatin());
        lblKelompok.setText(s.getKelompok());
        lblStatus.setText(s.getStatusKonservasi());
        chipStatus.setBackground(warnaStatus(s.getStatusKonservasi()));
        lblAsal.setText(html(s.getAsal()));
        lblHabitat.setText(html(s.getHabitat()));
        lblMakanan.setText(html(s.getMakanan()));
        lblCiri.setText(html(s.getCiriKelompok()));
        lblJadwal.setText(html(s.getJadwalMakan()));
    }

    private static String html(String teks) {
        return "<html><div style='width:360px'>" + teks + "</div></html>";
    }

    /** Warna chip status konservasi: makin terancam makin merah. */
    private Color warnaStatus(String status) {
        Color latar;
        if (status.startsWith("Kritis")) {
            latar = new Color(0xFDE3E1);
            lblStatus.setForeground(MERAH);
        } else if (status.startsWith("Terancam")) {
            latar = new Color(0xFFE9D2);
            lblStatus.setForeground(ORANYE);
        } else if (status.startsWith("Rentan")) {
            latar = new Color(0xFFF3C9);
            lblStatus.setForeground(KUNING);
        } else {
            latar = HIJAU_MUDA;
            lblStatus.setForeground(HIJAU_TUA);
        }
        return latar;
    }
}
