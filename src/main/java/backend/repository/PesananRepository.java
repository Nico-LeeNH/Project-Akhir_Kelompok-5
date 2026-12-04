package backend.repository;

import backend.model.HargaTiket;
import backend.model.Pesanan;

import java.util.List;

/**
 * Kontrak penyimpanan pesanan. Controller hanya mengenal interface ini, sehingga data bisa
 * disimpan di memori ({@link PesananMemoriRepository}) maupun tempat lain di kemudian hari
 * tanpa mengubah logika bisnis.
 */
public interface PesananRepository {

    /** Menyimpan satu pesanan baru. */
    void simpan(Pesanan pesanan);

    /** Menghapus pesanan berdasarkan kode. @return true jika ada pesanan yang terhapus */
    boolean hapus(String kode);

    /**
     * Membaca seluruh pesanan, diurutkan dari yang paling lama dibuat.
     *
     * @param daftarKategori kategori tiket yang dikenal; dipakai untuk mengubah nama kategori
     *                       di penyimpanan kembali menjadi objek tiket
     */
    List<Pesanan> semua(List<HargaTiket> daftarKategori);

    /** @return nomor urut pesanan terbesar yang pernah dipakai (0 jika belum ada), untuk kode KBH-xxx */
    int nomorTerakhir();

    /** @return nama penyimpanan untuk ditampilkan ke pengguna, misalnya "Memori" */
    String getNama();
}
