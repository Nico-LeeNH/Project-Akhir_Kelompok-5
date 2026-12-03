package backend.model;

/**
 * ABSTRACT CLASS: kerangka dasar semua jenis tiket.
 *
 * Kelas ini menyimpan data yang dimiliki semua tiket (nama kategori, deskripsi,
 * harga satuan) beserta perilaku yang sama untuk semua tiket (validasi jumlah,
 * harga dasar, tampilan teks). Perilaku yang berbeda tiap kategori, yaitu
 * {@link #hitungHarga(int)}, sengaja dibiarkan abstrak agar WAJIB ditulis
 * oleh setiap subclass.
 *
 * Kelas ini tidak bisa dibuat objeknya secara langsung ("new Tiket()" tidak valid).
 */
public abstract class Tiket implements HargaTiket {

    private final String namaKategori;
    private final String deskripsi;
    private final int hargaSatuan;

    /**
     * @param namaKategori nama kategori tiket (tidak boleh kosong)
     * @param deskripsi    penjelasan singkat kategori
     * @param hargaSatuan  harga dasar per orang (harus lebih dari 0)
     */
    protected Tiket(String namaKategori, String deskripsi, int hargaSatuan) {
        if (namaKategori == null || namaKategori.isBlank()) {
            throw new IllegalArgumentException("Nama kategori tiket tidak boleh kosong.");
        }
        if (hargaSatuan <= 0) {
            throw new IllegalArgumentException("Harga satuan harus lebih dari 0.");
        }
        this.namaKategori = namaKategori;
        this.deskripsi = deskripsi == null ? "" : deskripsi;
        this.hargaSatuan = hargaSatuan;
    }

    @Override
    public String getNamaKategori() {
        return namaKategori;
    }

    @Override
    public String getDeskripsi() {
        return deskripsi;
    }

    @Override
    public int getHargaSatuan() {
        return hargaSatuan;
    }

    /**
     * Method abstrak: setiap subclass wajib menentukan aturan harganya sendiri.
     * Inilah titik terjadinya polymorphism pada program ini.
     */
    @Override
    public abstract int hitungHarga(int jumlah);

    /** Perilaku bawaan: tidak ada diskon. Subclass boleh menimpa (override). */
    @Override
    public String getKeteranganDiskon(int jumlah) {
        return "Tidak ada diskon.";
    }

    /**
     * Harga dasar tanpa diskon atau biaya tambahan (harga satuan x jumlah).
     * Dipakai ulang oleh subclass agar tidak menulis rumus yang sama berulang kali.
     */
    protected int hargaDasar(int jumlah) {
        validasiJumlah(jumlah);
        return hargaSatuan * jumlah;
    }

    /** Memastikan jumlah tiket valid. */
    protected static void validasiJumlah(int jumlah) {
        if (jumlah < 1) {
            throw new IllegalArgumentException("Jumlah tiket minimal 1.");
        }
    }

    /** Teks inilah yang tampil pada dropdown kategori di GUI. */
    @Override
    public String toString() {
        return namaKategori + " (" + deskripsi + ")";
    }
}
