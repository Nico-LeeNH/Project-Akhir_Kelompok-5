package view;

import controller.PemesananController;
import controller.PemesananException;
import model.HargaTiket;
import model.Pesanan;
import util.FormatUtil;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Graphics;
import java.awt.Insets;
import java.text.ParseException;
import java.time.LocalDate;

/**
 * Isi tampilan utama aplikasi Pemesanan Tiket Kebun Binatang (form, tabel, ringkasan).
 *
 * Kelas ini hanya mengurus tampilan dan menangkap aksi pengguna. Seluruh logika
 * (validasi, perhitungan, penyimpanan) diserahkan kepada {@link PemesananController}.
 */
public class MainPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    // Palet warna: hijau lembut untuk tema kebun binatang, netral untuk sisanya.
    private static final Color HIJAU_TUA = new Color(0x1F4D2B);
    private static final Color HIJAU = new Color(0x2E7D32);
    private static final Color HIJAU_MUDA = new Color(0xE8F3E4);
    private static final Color LATAR = new Color(0xF4F7F2);
    private static final Color GARIS = new Color(0xD5DED1);
    private static final Color TEKS_ABU = new Color(0x6B7A6B);
    private static final Color MERAH = new Color(0xC62828);

    private static final String FONT = "Segoe UI";
    private static final String[] KOLOM_TABEL =
            {"Kode", "Nama Pemesan", "Tanggal", "Kategori", "Jumlah", "Total"};

    private final transient PemesananController controller;

    // Komponen form
    private final JTextField txtNama = new JTextField();
    private final JTextField txtTanggal = new JTextField();
    private final JComboBox<HargaTiket> cmbKategori = new JComboBox<>();
    private final JSpinner spnJumlah =
            new JSpinner(new SpinnerNumberModel(1, 1, PemesananController.MAKS_JUMLAH_TIKET, 1));

    // Komponen hasil perhitungan
    private final JLabel lblHargaSatuan = new JLabel();
    private final JLabel lblKeterangan = new JLabel();
    private final JLabel lblTotal = new JLabel();

    // Komponen tabel dan ringkasan
    private final DefaultTableModel modelTabel;
    private final JTable tabel;
    private final JLabel lblJumlahPesanan = new JLabel();
    private final JLabel lblTiketTerjual = new JLabel();
    private final JLabel lblPendapatan = new JLabel();

    public MainPanel(PemesananController controller) {
        super(new BorderLayout());
        this.controller = controller;

        modelTabel = new DefaultTableModel(KOLOM_TABEL, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // tabel hanya untuk dibaca
            }
        };
        tabel = new JTable(modelTabel) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getRowCount() == 0) { // pesan kosong agar tabel tidak terlihat "rusak"
                    g.setColor(TEKS_ABU);
                    g.setFont(new Font(FONT, Font.PLAIN, 14));
                    String teks = "Belum ada pesanan. Isi form lalu tekan Pesan Tiket.";
                    int lebar = g.getFontMetrics().stringWidth(teks);
                    g.drawString(teks, (getWidth() - lebar) / 2, 70);
                }
            }
        };

        isiKategori();
        susunTampilan();
        pasangAksi();
        resetForm();
        perbaruiRingkasan();
    }

    // ------------------------------------------------------------------
    // Penyusunan tampilan
    // ------------------------------------------------------------------

    private void isiKategori() {
        // Dropdown berisi objek bertipe HargaTiket; teksnya berasal dari toString() tiap kategori.
        for (HargaTiket kategori : controller.getDaftarKategori()) {
            cmbKategori.addItem(kategori);
        }
    }

    private void susunTampilan() {
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(LATAR);

        JPanel isi = new JPanel(new BorderLayout(14, 0));
        isi.setOpaque(false);
        isi.add(buatPanelForm(), BorderLayout.WEST);
        isi.add(buatPanelTabel(), BorderLayout.CENTER);

        JPanel tengah = new JPanel(new BorderLayout(0, 14));
        tengah.setOpaque(false);
        tengah.setBorder(BorderFactory.createEmptyBorder(0, 16, 14, 16));
        tengah.add(isi, BorderLayout.CENTER);
        tengah.add(buatPanelBawah(), BorderLayout.SOUTH);

        root.add(buatHeader(), BorderLayout.NORTH);
        root.add(tengah, BorderLayout.CENTER);
        add(root, BorderLayout.CENTER);
    }

    private JPanel buatHeader() {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(HIJAU_TUA);
        header.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));

        JLabel judul = new JLabel("Tiket Kebun Binatang");
        judul.setForeground(Color.WHITE);
        judul.setFont(new Font(FONT, Font.BOLD, 24));
        judul.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subjudul = new JLabel("Pesan tiket masuk dengan mudah dan lihat total harganya secara langsung");
        subjudul.setForeground(new Color(0xB9D8BD));
        subjudul.setFont(new Font(FONT, Font.PLAIN, 13));
        subjudul.setAlignmentX(Component.LEFT_ALIGNMENT);

        header.add(judul);
        header.add(Box.createVerticalStrut(2));
        header.add(subjudul);
        return header;
    }

    private JPanel buatKartu(String judulKartu) {
        RoundedPanel kartu = new RoundedPanel(new BorderLayout(0, 10), 18, Color.WHITE, GARIS);
        kartu.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        JLabel lbl = new JLabel(judulKartu);
        lbl.setFont(new Font(FONT, Font.BOLD, 15));
        lbl.setForeground(HIJAU_TUA);
        kartu.add(lbl, BorderLayout.NORTH);
        return kartu;
    }

    private JPanel buatPanelForm() {
        JPanel kartu = buatKartu("Form Pemesanan");
        kartu.setPreferredSize(new Dimension(360, 0));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.NORTHWEST;

        gayaInput(txtNama);
        gayaInput(txtTanggal);
        gayaCombo();
        gayaSpinner();

        int baris = 0;
        baris = tambahField(form, c, baris, "Nama pemesan", txtNama);
        baris = tambahField(form, c, baris, "Tanggal kunjungan  (" + PemesananController.POLA_TANGGAL + ")", txtTanggal);
        baris = tambahField(form, c, baris, "Kategori tiket", cmbKategori);
        baris = tambahField(form, c, baris, "Jumlah tiket", spnJumlah);

        // Kotak hasil perhitungan
        RoundedPanel hasil = new RoundedPanel(new GridBagLayout(), 14, HIJAU_MUDA, null);
        hasil.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        GridBagConstraints h = new GridBagConstraints();
        h.gridx = 0;
        h.weightx = 1;
        h.fill = GridBagConstraints.HORIZONTAL;
        h.anchor = GridBagConstraints.WEST;

        lblHargaSatuan.setFont(new Font(FONT, Font.BOLD, 13));
        lblHargaSatuan.setForeground(HIJAU_TUA);
        lblKeterangan.setFont(new Font(FONT, Font.PLAIN, 12));
        lblKeterangan.setForeground(TEKS_ABU);
        lblKeterangan.setVerticalAlignment(SwingConstants.TOP);
        lblKeterangan.setPreferredSize(new Dimension(280, 34));
        JLabel lblTotalJudul = new JLabel("Total pembayaran");
        lblTotalJudul.setFont(new Font(FONT, Font.PLAIN, 12));
        lblTotalJudul.setForeground(TEKS_ABU);
        lblTotal.setFont(new Font(FONT, Font.BOLD, 28));
        lblTotal.setForeground(HIJAU_TUA);

        h.gridy = 0;
        hasil.add(lblHargaSatuan, h);
        h.gridy = 1;
        hasil.add(lblKeterangan, h);
        h.gridy = 2;
        h.insets = new Insets(8, 0, 0, 0);
        hasil.add(lblTotalJudul, h);
        h.gridy = 3;
        h.insets = new Insets(0, 0, 0, 0);
        hasil.add(lblTotal, h);

        c.gridy = baris++;
        c.insets = new Insets(14, 0, 0, 0);
        form.add(hasil, c);

        // Tombol aksi
        RoundButton btnPesan = new RoundButton("Pesan Tiket", HIJAU, Color.WHITE);
        RoundButton btnHitung = new RoundButton("Hitung", HIJAU_MUDA, HIJAU_TUA);
        RoundButton btnReset = new RoundButton("Reset", new Color(0xECEFEA), new Color(0x37474F));

        btnPesan.addActionListener(e -> prosesPesan());
        btnHitung.addActionListener(e -> perbaruiPratinjau());
        btnReset.addActionListener(e -> resetForm());

        JPanel panelTombol = new JPanel(new GridBagLayout());
        panelTombol.setOpaque(false);
        GridBagConstraints t = new GridBagConstraints();
        t.fill = GridBagConstraints.HORIZONTAL;
        t.gridy = 0;
        t.weightx = 2;
        panelTombol.add(btnPesan, t);
        t.weightx = 1;
        t.insets = new Insets(0, 8, 0, 0);
        panelTombol.add(btnHitung, t);
        panelTombol.add(btnReset, t);

        c.gridy = baris;
        c.insets = new Insets(14, 0, 0, 0);
        form.add(panelTombol, c);

        c.gridy = baris + 1;
        c.weighty = 1;
        form.add(Box.createGlue(), c);

        kartu.add(form, BorderLayout.CENTER);
        return kartu;
    }

    private int tambahField(JPanel panel, GridBagConstraints c, int baris, String teksLabel, JComponent input) {
        JLabel label = new JLabel(teksLabel);
        label.setFont(new Font(FONT, Font.PLAIN, 12));
        label.setForeground(TEKS_ABU);
        c.gridy = baris;
        c.insets = new Insets(baris == 0 ? 0 : 10, 0, 3, 0);
        panel.add(label, c);
        c.gridy = baris + 1;
        c.insets = new Insets(0, 0, 0, 0);
        panel.add(input, c);
        return baris + 2;
    }

    private void gayaInput(JTextField field) {
        field.setFont(new Font(FONT, Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GARIS),
                BorderFactory.createEmptyBorder(7, 9, 7, 9)));
    }

    private void gayaCombo() {
        cmbKategori.setFont(new Font(FONT, Font.PLAIN, 13));
        cmbKategori.setBackground(Color.WHITE);
        cmbKategori.setPreferredSize(new Dimension(100, 36));
    }

    private void gayaSpinner() {
        spnJumlah.setFont(new Font(FONT, Font.PLAIN, 14));
        spnJumlah.setBorder(BorderFactory.createLineBorder(GARIS));
        JTextField editor = ((JSpinner.DefaultEditor) spnJumlah.getEditor()).getTextField();
        editor.setFont(new Font(FONT, Font.PLAIN, 14));
        editor.setHorizontalAlignment(SwingConstants.LEFT);
        editor.setBorder(BorderFactory.createEmptyBorder(6, 9, 6, 9));
        spnJumlah.setPreferredSize(new Dimension(100, 36));
    }

    private JPanel buatPanelTabel() {
        JPanel kartu = buatKartu("Riwayat Pesanan");

        tabel.setFont(new Font(FONT, Font.PLAIN, 13));
        tabel.setRowHeight(32);
        tabel.setFillsViewportHeight(true);
        tabel.setShowGrid(false);
        tabel.setIntercellSpacing(new Dimension(0, 0));
        tabel.setSelectionBackground(new Color(0xCFE8CC));
        tabel.setSelectionForeground(Color.BLACK);
        tabel.getTableHeader().setReorderingAllowed(false);
        tabel.getTableHeader().setPreferredSize(new Dimension(100, 34));
        tabel.getTableHeader().setDefaultRenderer(new SelRenderer(true));

        SelRenderer kiri = new SelRenderer(false);
        SelRenderer kanan = new SelRenderer(false);
        kanan.setHorizontalAlignment(SwingConstants.RIGHT);
        for (int i = 0; i < KOLOM_TABEL.length; i++) {
            tabel.getColumnModel().getColumn(i).setCellRenderer(i >= 4 ? kanan : kiri);
        }
        int[] lebar = {80, 140, 100, 140, 80, 105};
        for (int i = 0; i < lebar.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }

        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setColumnHeaderView(tabel.getTableHeader());
        scroll.setBorder(BorderFactory.createLineBorder(GARIS));
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setPreferredSize(new Dimension(620, 380));
        kartu.add(scroll, BorderLayout.CENTER);
        return kartu;
    }

    /** Renderer sel tabel: baris belang halus, teks diberi jarak, header berwarna hijau muda. */
    private static class SelRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;
        private final boolean header;

        SelRenderer(boolean header) {
            this.header = header;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focus, int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, false, row, column);
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            if (header) {
                setBackground(HIJAU_MUDA);
                setForeground(HIJAU_TUA);
                setFont(new Font(FONT, Font.BOLD, 13));
                setHorizontalAlignment(column >= 4 ? SwingConstants.RIGHT : SwingConstants.LEFT);
            } else if (!selected) {
                setBackground(row % 2 == 0 ? Color.WHITE : new Color(0xF8FAF6));
                setForeground(Color.BLACK);
            }
            return this;
        }
    }

    private JPanel buatPanelBawah() {
        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setOpaque(false);

        JPanel statistik = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        statistik.setOpaque(false);
        statistik.add(buatChip("Pesanan", lblJumlahPesanan));
        statistik.add(buatChip("Tiket terjual", lblTiketTerjual));
        statistik.add(buatChip("Total pendapatan", lblPendapatan));

        RoundButton btnHapus = new RoundButton("Hapus Pesanan", MERAH, Color.WHITE);
        btnHapus.addActionListener(e -> hapusPesananTerpilih());

        JPanel kananPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        kananPanel.setOpaque(false);
        kananPanel.add(btnHapus);

        bawah.add(statistik, BorderLayout.WEST);
        bawah.add(kananPanel, BorderLayout.EAST);
        return bawah;
    }

    private JPanel buatChip(String judul, JLabel nilai) {
        RoundedPanel chip = new RoundedPanel(new BorderLayout(10, 0), 14, Color.WHITE, GARIS);
        chip.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
        JLabel lblJudul = new JLabel(judul);
        lblJudul.setFont(new Font(FONT, Font.PLAIN, 12));
        lblJudul.setForeground(TEKS_ABU);
        nilai.setFont(new Font(FONT, Font.BOLD, 15));
        nilai.setForeground(HIJAU_TUA);
        chip.add(lblJudul, BorderLayout.WEST);
        chip.add(nilai, BorderLayout.CENTER);
        return chip;
    }

    // ------------------------------------------------------------------
    // Penanganan aksi
    // ------------------------------------------------------------------

    private void pasangAksi() {
        // Pratinjau total ikut berubah otomatis saat kategori atau jumlah diganti.
        cmbKategori.addActionListener(e -> perbaruiPratinjau());
        spnJumlah.addChangeListener(e -> perbaruiPratinjau());
    }

    /** Menampilkan harga satuan, keterangan diskon, dan total untuk pilihan saat ini. */
    private void perbaruiPratinjau() {
        HargaTiket tiket = (HargaTiket) cmbKategori.getSelectedItem();
        if (tiket == null) {
            return;
        }
        int jumlah = ((Number) spnJumlah.getValue()).intValue();

        // POLYMORPHISM: pemanggilan yang sama, hasil berbeda tergantung objek tiket yang dipilih.
        lblHargaSatuan.setText(FormatUtil.rupiah(tiket.getHargaSatuan()) + " / orang");
        lblKeterangan.setText("<html>" + tiket.getKeteranganDiskon(jumlah) + "</html>");
        lblTotal.setText(FormatUtil.rupiah(controller.hitungTotal(tiket, jumlah)));
    }

    private void prosesPesan() {
        try {
            spnJumlah.commitEdit(); // pastikan angka yang sedang diketik ikut terbaca
        } catch (ParseException e) {
            tampilkanError("Jumlah tiket harus berupa angka bulat.");
            return;
        }

        HargaTiket tiket = (HargaTiket) cmbKategori.getSelectedItem();
        int jumlah = ((Number) spnJumlah.getValue()).intValue();

        try {
            Pesanan pesanan = controller.buatPesanan(
                    txtNama.getText(), txtTanggal.getText(), tiket, jumlah);
            tambahkanKeTabel(pesanan);
            perbaruiRingkasan();

            tampilkanInfo("Pemesanan Berhasil",
                    "<html><b>Pesanan berhasil dibuat!</b><br><br>"
                            + "Kode: " + pesanan.getKode() + "<br>"
                            + "Kategori: " + pesanan.getTiket().getNamaKategori() + "<br>"
                            + "Jumlah: " + pesanan.getJumlah() + " tiket<br>"
                            + "Total: <b>" + FormatUtil.rupiah(pesanan.getTotal()) + "</b></html>");
            resetForm();
        } catch (PemesananException e) {
            tampilkanError(e.getMessage());
        }
    }

    private void hapusPesananTerpilih() {
        int barisTampil = tabel.getSelectedRow();
        if (barisTampil < 0) {
            tampilkanInfo("Belum Ada Pilihan", "Pilih dulu satu pesanan pada tabel.");
            return;
        }
        int baris = tabel.convertRowIndexToModel(barisTampil);
        String kode = (String) modelTabel.getValueAt(baris, 0);

        if (konfirmasi("Konfirmasi Hapus", "Hapus pesanan " + kode + "?")
                && controller.hapusPesanan(kode)) {
            modelTabel.removeRow(baris);
            perbaruiRingkasan();
        }
    }

    private void resetForm() {
        txtNama.setText("");
        txtTanggal.setText(PemesananController.formatTanggal(LocalDate.now().plusDays(1)));
        cmbKategori.setSelectedIndex(0);
        spnJumlah.setValue(1);
        perbaruiPratinjau();
        txtNama.requestFocusInWindow();
    }

    private void tambahkanKeTabel(Pesanan p) {
        modelTabel.addRow(new Object[]{
                p.getKode(),
                p.getNamaPemesan(),
                PemesananController.formatTanggal(p.getTanggalKunjungan()),
                p.getTiket().getNamaKategori(),
                p.getJumlah(),
                FormatUtil.rupiah(p.getTotal())
        });
    }

    private void perbaruiRingkasan() {
        lblJumlahPesanan.setText(String.valueOf(controller.getDaftarPesanan().size()));
        lblTiketTerjual.setText(String.valueOf(controller.getTotalTiket()));
        lblPendapatan.setText(FormatUtil.rupiah(controller.getTotalPendapatan()));
    }

    private void tampilkanError(String pesan) {
        tampilkanPesan("Input Tidak Valid", pesan, JOptionPane.ERROR_MESSAGE);
    }

    private void tampilkanInfo(String judul, String pesan) {
        tampilkanPesan(judul, pesan, JOptionPane.INFORMATION_MESSAGE);
    }

    /** Menampilkan dialog pesan. Dibuat protected agar mudah diganti saat menguji tampilan. */
    protected void tampilkanPesan(String judul, String pesan, int jenis) {
        JOptionPane.showMessageDialog(this, pesan, judul, jenis);
    }

    /** Dialog konfirmasi Ya/Tidak. @return true jika pengguna memilih Ya */
    protected boolean konfirmasi(String judul, String pesan) {
        return JOptionPane.showConfirmDialog(this, pesan, judul,
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
    }
}
