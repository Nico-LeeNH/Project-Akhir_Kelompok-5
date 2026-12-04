package frontend.page;

import frontend.component.DialogModern;
import frontend.component.InputField;
import frontend.component.RoundButton;
import frontend.component.RoundedPanel;
import frontend.component.TabelRenderer;
import frontend.theme.Tema;

import backend.controller.PemesananController;
import backend.controller.PemesananException;
import backend.model.HargaTiket;
import backend.model.Pesanan;
import backend.util.FormatUtil;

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
import javax.swing.plaf.basic.BasicHTML;
import javax.swing.text.View;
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
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Insets;
import java.text.ParseException;
import java.time.LocalDate;

import static frontend.theme.Tema.*;

/**
 * Halaman 1: Pemesanan tiket (form, pratinjau harga, tabel riwayat, dan ringkasan).
 *
 * Kelas ini hanya mengurus tampilan dan menangkap aksi pengguna. Seluruh logika
 * (validasi, perhitungan, penyimpanan) diserahkan kepada {@link PemesananController}.
 */
public class PanelPemesanan extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final String[] KOLOM_TABEL =
            {"Kode", "Nama Pemesan", "Tanggal", "Kategori", "Jumlah", "Total"};

    private final transient PemesananController controller;

    // Komponen form
    private final InputField txtNama = new InputField("mis. Budi Santoso");
    private final InputField txtTanggal = new InputField(null);
    private final JComboBox<HargaTiket> cmbKategori = new JComboBox<>();
    private final JSpinner spnJumlah =
            new JSpinner(new SpinnerNumberModel(1, 1, PemesananController.MAKS_JUMLAH_TIKET, 1));

    // Komponen hasil perhitungan
    private final JLabel lblHargaSatuan = new JLabel();
    // Keterangan diskon: tinggi dihitung dari isi teks (bisa 1 atau 2 baris) agar tidak terpotong.
    private final JLabel lblKeterangan = new JLabel() {
        @Override
        public Dimension getPreferredSize() {
            Object html = getClientProperty(BasicHTML.propertyKey);
            if (!(html instanceof View)) {
                return super.getPreferredSize();
            }
            int lebar = getWidth() > 0 ? getWidth() : 300;
            View tampilan = (View) html;
            tampilan.setSize(lebar, 0);
            int tinggi = (int) Math.ceil(tampilan.getPreferredSpan(View.Y_AXIS));
            return new Dimension(300, Math.max(tinggi, getFontMetrics(getFont()).getHeight()));
        }
    };
    private final JLabel lblTotal = new JLabel();

    // Komponen tabel dan ringkasan
    private final DefaultTableModel modelTabel;
    private final JTable tabel;
    private final JLabel lblJumlahPesanan = new JLabel();
    private final JLabel lblTiketTerjual = new JLabel();
    private final JLabel lblPendapatan = new JLabel();

    public PanelPemesanan(PemesananController controller) {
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
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(TEKS_ABU);
                    g2.setFont(new Font(FONT, Font.PLAIN, 14));
                    String teks = "Belum ada pesanan. Isi form lalu tekan Pesan Tiket.";
                    int lebar = g2.getFontMetrics().stringWidth(teks);
                    g2.drawString(teks, (getWidth() - lebar) / 2, 80);
                    g2.dispose();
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
        JPanel isi = new JPanel(new BorderLayout(12, 0));
        isi.setOpaque(false);
        isi.add(buatPanelForm(), BorderLayout.WEST);
        isi.add(buatPanelTabel(), BorderLayout.CENTER);

        setBackground(LATAR);
        setBorder(BorderFactory.createEmptyBorder(20, 26, 20, 26));
        JPanel tengah = new JPanel(new BorderLayout(0, 10));
        tengah.setOpaque(false);
        tengah.add(isi, BorderLayout.CENTER);
        tengah.add(buatPanelBawah(), BorderLayout.SOUTH);
        add(tengah, BorderLayout.CENTER);
    }

    private JPanel buatKartu(String judulKartu) {
        return Tema.kartu(judulKartu);
    }

    private JPanel buatPanelForm() {
        JPanel kartu = buatKartu("Form Pemesanan");

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.NORTHWEST;

        Tema.gayaCombo(cmbKategori);
        Tema.gayaSpinner(spnJumlah);

        int baris = 0;
        baris = tambahField(form, c, baris, "Nama pemesan", txtNama);
        baris = tambahField(form, c, baris, "Tanggal kunjungan  (" + PemesananController.POLA_TANGGAL + ")", txtTanggal);
        baris = tambahField(form, c, baris, "Kategori tiket", cmbKategori);
        baris = tambahField(form, c, baris, "Jumlah tiket", spnJumlah);

        // Kotak hasil perhitungan
        RoundedPanel hasil = new RoundedPanel(new GridBagLayout(), 16, HIJAU_MUDA, null);
        hasil.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        GridBagConstraints h = new GridBagConstraints();
        h.gridx = 0;
        h.weightx = 1;
        h.fill = GridBagConstraints.HORIZONTAL;
        h.anchor = GridBagConstraints.WEST;

        lblHargaSatuan.setFont(new Font(FONT, Font.BOLD, 14));
        lblHargaSatuan.setForeground(HIJAU_TUA);
        lblKeterangan.setFont(new Font(FONT, Font.PLAIN, 12));
        lblKeterangan.setForeground(TEKS_ABU);
        lblKeterangan.setVerticalAlignment(SwingConstants.TOP);
        JLabel lblTotalJudul = new JLabel("Total pembayaran");
        lblTotalJudul.setFont(new Font(FONT, Font.PLAIN, 12));
        lblTotalJudul.setForeground(TEKS_ABU);
        lblTotal.setFont(new Font(FONT, Font.BOLD, 30));
        lblTotal.setForeground(HIJAU_TUA);

        h.gridy = 0;
        hasil.add(lblHargaSatuan, h);
        h.gridy = 1;
        hasil.add(lblKeterangan, h);
        h.gridy = 2;
        h.insets = new Insets(10, 0, 0, 0);
        hasil.add(lblTotalJudul, h);
        h.gridy = 3;
        h.insets = new Insets(0, 0, 0, 0);
        hasil.add(lblTotal, h);

        c.gridy = baris++;
        c.insets = new Insets(18, 0, 0, 0);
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
        t.insets = new Insets(0, 10, 0, 0);
        panelTombol.add(btnHitung, t);
        panelTombol.add(btnReset, t);

        c.gridy = baris;
        c.insets = new Insets(18, 0, 0, 0);
        form.add(panelTombol, c);

        c.gridy = baris + 1;
        c.weighty = 1;
        form.add(Box.createGlue(), c);

        kartu.add(form, BorderLayout.CENTER);
        // Tinggi mengikuti isi form agar tombol tidak terpotong; lebar tetap.
        kartu.setPreferredSize(null);
        kartu.setPreferredSize(new Dimension(400, kartu.getPreferredSize().height + 16));
        return kartu;
    }

    private int tambahField(JPanel panel, GridBagConstraints c, int baris, String teksLabel, JComponent input) {
        JLabel label = Tema.labelKecil(teksLabel);
        label.setFont(new Font(FONT, Font.BOLD, 12));
        c.gridy = baris;
        c.insets = new Insets(baris == 0 ? 0 : 12, 0, 5, 0);
        panel.add(label, c);
        c.gridy = baris + 1;
        c.insets = new Insets(0, 0, 0, 0);
        panel.add(input, c);
        return baris + 2;
    }

    private JPanel buatPanelTabel() {
        JPanel kartu = buatKartu("Riwayat Pesanan");

        JScrollPane scroll = Tema.gayaTabel(tabel, 42);
        tabel.getTableHeader().setDefaultRenderer(new TabelRenderer(true, 4));

        TabelRenderer kiri = new TabelRenderer(false, Integer.MAX_VALUE);
        TabelRenderer kanan = new TabelRenderer(false, Integer.MAX_VALUE);
        kanan.setHorizontalAlignment(SwingConstants.RIGHT);
        for (int i = 0; i < KOLOM_TABEL.length; i++) {
            tabel.getColumnModel().getColumn(i).setCellRenderer(i >= 4 ? kanan : kiri);
        }
        int[] lebar = {92, 135, 108, 140, 72, 110};
        for (int i = 0; i < lebar.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }

        scroll.setPreferredSize(new Dimension(680, 380));
        kartu.add(scroll, BorderLayout.CENTER);
        return kartu;
    }

    private JPanel buatPanelBawah() {
        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setOpaque(false);

        JPanel statistik = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        statistik.setOpaque(false);
        statistik.add(Tema.statTile("Pesanan", lblJumlahPesanan));
        statistik.add(Tema.statTile("Tiket terjual", lblTiketTerjual));
        statistik.add(Tema.statTile("Total pendapatan", lblPendapatan));

        RoundButton btnHapus = new RoundButton("Hapus Pesanan", MERAH, Color.WHITE);
        btnHapus.addActionListener(e -> hapusPesananTerpilih());

        JPanel kananPanel = new JPanel(new java.awt.GridBagLayout());
        kananPanel.setOpaque(false);
        kananPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 3));
        kananPanel.add(btnHapus);

        bawah.add(statistik, BorderLayout.WEST);
        bawah.add(kananPanel, BorderLayout.EAST);
        return bawah;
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

            tampilkanSukses("Pemesanan Berhasil",
                    "<html>Pesanan kamu sudah tercatat.<br><br>"
                            + "Kode: <b>" + pesanan.getKode() + "</b><br>"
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

    /** Dialog berhasil (ikon centang). Memakai PLAIN_MESSAGE sebagai penanda jenis "berhasil". */
    private void tampilkanSukses(String judul, String pesan) {
        tampilkanPesan(judul, pesan, JOptionPane.PLAIN_MESSAGE);
    }

    /** Menampilkan dialog pesan. Dibuat protected agar mudah diganti saat menguji tampilan. */
    protected void tampilkanPesan(String judul, String pesan, int jenis) {
        DialogModern.tampil(this, judul, pesan, jenis);
    }

    /** Dialog konfirmasi hapus. @return true jika pengguna memilih Ya */
    protected boolean konfirmasi(String judul, String pesan) {
        return DialogModern.konfirmasi(this, judul, pesan, "Ya, Hapus", MERAH);
    }
}