package backend.model;

import java.time.LocalDate;

/**
 * Data satu transaksi pemesanan tiket.
 *
 * Objek ini bersifat immutable (tidak bisa diubah setelah dibuat). Total harga
 * dihitung sekali saat objek dibuat dengan memanggil {@link HargaTiket#hitungHarga(int)}.
 * Perhatikan bahwa Pesanan hanya memegang referensi bertipe interface HargaTiket,
 * bukan kelas konkret tertentu, sehingga ia bekerja untuk semua kategori tiket.
 */
public class Pesanan {

    private final String kode;
    private final String namaPemesan;
    private final LocalDate tanggalKunjungan;
    private final HargaTiket tiket;
    private final int jumlah;
    private final int total;

    public Pesanan(String kode, String namaPemesan, LocalDate tanggalKunjungan,
                   HargaTiket tiket, int jumlah) {
        this.kode = kode;
        this.namaPemesan = namaPemesan;
        this.tanggalKunjungan = tanggalKunjungan;
        this.tiket = tiket;
        this.jumlah = jumlah;
        this.total = tiket.hitungHarga(jumlah); // POLYMORPHISM: aturan harga ditentukan objek tiket
    }

    public String getKode() {
        return kode;
    }

    public String getNamaPemesan() {
        return namaPemesan;
    }

    public LocalDate getTanggalKunjungan() {
        return tanggalKunjungan;
    }

    public HargaTiket getTiket() {
        return tiket;
    }

    public int getJumlah() {
        return jumlah;
    }

    public int getTotal() {
        return total;
    }
}
