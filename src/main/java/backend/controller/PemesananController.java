package backend.controller;

import backend.database.PenyimpananException;
import backend.database.PesananMemoriRepository;
import backend.database.PesananRepository;
import backend.model.HargaTiket;
import backend.model.Pesanan;
import backend.model.RingkasanKategori;
import backend.model.TiketAnak;
import backend.model.TiketDewasa;
import backend.model.TiketPelajar;
import backend.model.TiketRombongan;
import backend.model.TiketWisatawanAsing;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Pengendali logika bisnis pemesanan tiket.
 *
 * GUI (package frontend) tidak menghitung apa pun sendiri; semua validasi, penyimpanan
 * pesanan, dan perhitungan ringkasan dilakukan di sini. Pembagian ini membuat kode
 * rapi dan logikanya mudah diuji tanpa membuka jendela.
 */
public class PemesananController {

    public static final int MAKS_JUMLAH_TIKET = 100;
    public static final int MAKS_PANJANG_NAMA = 50;
    public static final String POLA_TANGGAL = "dd-MM-yyyy";

    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT);

    private final List<HargaTiket> daftarKategori = new ArrayList<>();
    private final List<Pesanan> daftarPesanan = new ArrayList<>();
    private final PesananRepository repository;
    private int nomorUrut;

    /** Membuat controller dengan penyimpanan di memori (data hilang saat aplikasi ditutup). */
    public PemesananController() {
        this(new PesananMemoriRepository());
    }

    /** Membuat controller dengan penyimpanan yang dipilih, misalnya database MySQL. */
    public PemesananController(PesananRepository repository) {
        this.repository = repository;
        // Semua kategori disimpan sebagai tipe interface HargaTiket (POLYMORPHISM).
        daftarKategori.add(new TiketDewasa());
        daftarKategori.add(new TiketAnak());
        daftarKategori.add(new TiketPelajar());
        daftarKategori.add(new TiketRombongan());
        daftarKategori.add(new TiketWisatawanAsing());

        // Muat pesanan yang sudah tersimpan, lalu lanjutkan nomor urut kodenya.
        daftarPesanan.addAll(repository.semua(daftarKategori));
        nomorUrut = repository.nomorTerakhir();
    }

    /** @return nama penyimpanan yang dipakai, misalnya "MySQL" atau "Memori" */
    public String getNamaPenyimpanan() {
        return repository.getNama();
    }

    /** @return daftar kategori tiket yang tersedia (tidak bisa diubah dari luar) */
    public List<HargaTiket> getDaftarKategori() {
        return Collections.unmodifiableList(daftarKategori);
    }

    /** @return seluruh pesanan yang sudah dibuat (tidak bisa diubah dari luar) */
    public List<Pesanan> getDaftarPesanan() {
        return Collections.unmodifiableList(daftarPesanan);
    }

    /**
     * Menghitung total harga tanpa menyimpan pesanan (dipakai untuk pratinjau di GUI).
     * Method ini tidak tahu kategori apa yang dipilih; objek tiketlah yang menentukan hasilnya.
     */
    public int hitungTotal(HargaTiket tiket, int jumlah) {
        return tiket.hitungHarga(jumlah);
    }

    /**
     * Memvalidasi input lalu menyimpan pesanan baru.
     *
     * @param namaPemesan  nama pemesan (wajib diisi, maks. {@value #MAKS_PANJANG_NAMA} karakter)
     * @param tanggalTeks  tanggal kunjungan berformat dd-MM-yyyy, tidak boleh sudah lewat
     * @param tiket        kategori tiket yang dipilih
     * @param jumlah       jumlah tiket, 1 sampai {@value #MAKS_JUMLAH_TIKET}
     * @return pesanan yang berhasil dibuat
     * @throws PemesananException jika ada input yang tidak valid
     */
    public Pesanan buatPesanan(String namaPemesan, String tanggalTeks,
                               HargaTiket tiket, int jumlah) throws PemesananException {
        String nama = namaPemesan == null ? "" : namaPemesan.trim();
        if (nama.isEmpty()) {
            throw new PemesananException("Nama pemesan wajib diisi.");
        }
        if (nama.length() > MAKS_PANJANG_NAMA) {
            throw new PemesananException("Nama pemesan maksimal " + MAKS_PANJANG_NAMA + " karakter.");
        }

        LocalDate tanggal = parseTanggal(tanggalTeks);
        if (tanggal.isBefore(LocalDate.now())) {
            throw new PemesananException("Tanggal kunjungan tidak boleh sebelum hari ini.");
        }

        if (tiket == null) {
            throw new PemesananException("Kategori tiket belum dipilih.");
        }
        if (jumlah < 1 || jumlah > MAKS_JUMLAH_TIKET) {
            throw new PemesananException("Jumlah tiket harus antara 1 dan " + MAKS_JUMLAH_TIKET + ".");
        }

        String kode = String.format("KBH-%03d", nomorUrut + 1);
        Pesanan pesanan = new Pesanan(kode, nama, tanggal, tiket, jumlah);
        try {
            repository.simpan(pesanan);
        } catch (PenyimpananException e) {
            throw new PemesananException(e.getMessage() + " Periksa koneksi database.");
        }
        nomorUrut++;
        daftarPesanan.add(pesanan);
        return pesanan;
    }

    /**
     * Menghapus pesanan berdasarkan kode.
     *
     * @return true jika pesanan ditemukan dan dihapus
     */
    public boolean hapusPesanan(String kode) {
        try {
            if (!repository.hapus(kode)) {
                return false;
            }
        } catch (PenyimpananException e) {
            return false;
        }
        return daftarPesanan.removeIf(p -> p.getKode().equals(kode));
    }

    /** @return total uang dari seluruh pesanan */
    public int getTotalPendapatan() {
        int total = 0;
        for (Pesanan p : daftarPesanan) {
            total += p.getTotal();
        }
        return total;
    }

    /** @return banyak tiket dari seluruh pesanan */
    public int getTotalTiket() {
        int total = 0;
        for (Pesanan p : daftarPesanan) {
            total += p.getJumlah();
        }
        return total;
    }

    /**
     * Menghitung ringkasan penjualan untuk setiap kategori tiket (termasuk yang belum terjual).
     * Urutannya sama dengan {@link #getDaftarKategori()}.
     */
    public List<RingkasanKategori> getRingkasanPerKategori() {
        List<RingkasanKategori> hasil = new ArrayList<>();
        for (HargaTiket kategori : daftarKategori) {
            int pesanan = 0;
            int tiket = 0;
            int pendapatan = 0;
            for (Pesanan p : daftarPesanan) {
                if (p.getTiket().getNamaKategori().equals(kategori.getNamaKategori())) {
                    pesanan++;
                    tiket += p.getJumlah();
                    pendapatan += p.getTotal();
                }
            }
            hasil.add(new RingkasanKategori(kategori.getNamaKategori(), pesanan, tiket, pendapatan));
        }
        return hasil;
    }

    /** @return ringkasan kategori dengan tiket terjual terbanyak, atau null jika belum ada penjualan */
    public RingkasanKategori getKategoriTerlaris() {
        RingkasanKategori terlaris = null;
        for (RingkasanKategori r : getRingkasanPerKategori()) {
            if (r.getJumlahTiket() > 0 && (terlaris == null || r.getJumlahTiket() > terlaris.getJumlahTiket())) {
                terlaris = r;
            }
        }
        return terlaris;
    }

    /** Mengubah teks dd-MM-yyyy menjadi LocalDate, atau melempar PemesananException. */
    public static LocalDate parseTanggal(String teks) throws PemesananException {
        if (teks == null || teks.isBlank()) {
            throw new PemesananException("Tanggal kunjungan wajib diisi (format " + POLA_TANGGAL + ").");
        }
        try {
            return LocalDate.parse(teks.trim(), FORMAT_TANGGAL);
        } catch (DateTimeParseException e) {
            throw new PemesananException("Format tanggal tidak valid. Gunakan " + POLA_TANGGAL
                    + ", contoh: 25-12-2026.");
        }
    }

    /** Mengubah LocalDate menjadi teks dd-MM-yyyy. */
    public static String formatTanggal(LocalDate tanggal) {
        return FORMAT_TANGGAL.format(tanggal);
    }
}