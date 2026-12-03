package backend.model;

/**
 * INTERFACE: kontrak yang harus dipenuhi oleh setiap kategori tiket.
 *
 * Interface ini hanya menjelaskan "apa" yang bisa dilakukan sebuah tiket,
 * tanpa menentukan "bagaimana" cara menghitungnya. Setiap kategori tiket
 * (Dewasa, Anak, Pelajar, Rombongan, Wisatawan Asing) mengimplementasikan
 * kontrak ini dengan aturan harganya sendiri.
 *
 * Bagian lain program (controller dan GUI) cukup mengenal tipe HargaTiket,
 * sehingga kategori baru bisa ditambahkan tanpa mengubah kode mereka.
 */
public interface HargaTiket {

    /** @return nama kategori, contoh "Dewasa" */
    String getNamaKategori();

    /** @return penjelasan singkat syarat kategori, contoh "Usia 13 tahun ke atas" */
    String getDeskripsi();

    /** @return harga dasar per orang dalam rupiah (sebelum diskon / biaya tambahan) */
    int getHargaSatuan();

    /**
     * Menghitung total harga untuk sejumlah tiket sesuai aturan kategori.
     *
     * @param jumlah banyak tiket (harus lebih dari 0)
     * @return total yang harus dibayar dalam rupiah
     * @throws IllegalArgumentException jika jumlah kurang dari 1
     */
    int hitungHarga(int jumlah);

    /**
     * Memberi keterangan diskon / biaya tambahan yang berlaku untuk jumlah tertentu.
     *
     * @param jumlah banyak tiket
     * @return teks keterangan untuk ditampilkan ke pengguna
     */
    String getKeteranganDiskon(int jumlah);
}
