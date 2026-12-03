package backend.model;

/** Ringkasan penjualan satu kategori tiket. Objek ini immutable. */
public class RingkasanKategori {

    private final String namaKategori;
    private final int jumlahPesanan;
    private final int jumlahTiket;
    private final int pendapatan;

    public RingkasanKategori(String namaKategori, int jumlahPesanan, int jumlahTiket, int pendapatan) {
        this.namaKategori = namaKategori;
        this.jumlahPesanan = jumlahPesanan;
        this.jumlahTiket = jumlahTiket;
        this.pendapatan = pendapatan;
    }

    public String getNamaKategori() {
        return namaKategori;
    }

    public int getJumlahPesanan() {
        return jumlahPesanan;
    }

    public int getJumlahTiket() {
        return jumlahTiket;
    }

    public int getPendapatan() {
        return pendapatan;
    }
}
