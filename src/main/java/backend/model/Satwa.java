package backend.model;

/**
 * ABSTRACT CLASS: kerangka dasar semua satwa pada katalog kebun binatang.
 *
 * Data yang sama untuk semua satwa (nama, habitat, makanan, status konservasi) disimpan di sini.
 * Tiga hal yang berbeda tiap kelompok satwa, yaitu {@link #getKelompok()},
 * {@link #getCiriKelompok()}, dan {@link #getJadwalMakan()}, sengaja dibiarkan abstrak
 * sehingga WAJIB ditulis oleh setiap subclass (Mamalia, Burung, Reptil).
 */
public abstract class Satwa {

    private final String nama;
    private final String namaLatin;
    private final String asal;
    private final String habitat;
    private final String makanan;
    private final String statusKonservasi;

    protected Satwa(String nama, String namaLatin, String asal, String habitat,
                    String makanan, String statusKonservasi) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama satwa tidak boleh kosong.");
        }
        this.nama = nama;
        this.namaLatin = namaLatin;
        this.asal = asal;
        this.habitat = habitat;
        this.makanan = makanan;
        this.statusKonservasi = statusKonservasi;
    }

    public String getNama() {
        return nama;
    }

    public String getNamaLatin() {
        return namaLatin;
    }

    public String getAsal() {
        return asal;
    }

    public String getHabitat() {
        return habitat;
    }

    public String getMakanan() {
        return makanan;
    }

    /** @return status konservasi IUCN, contoh "Kritis (CR)" */
    public String getStatusKonservasi() {
        return statusKonservasi;
    }

    /** @return nama kelompok satwa, contoh "Mamalia" */
    public abstract String getKelompok();

    /** @return ciri utama yang dimiliki seluruh satwa dalam kelompok ini */
    public abstract String getCiriKelompok();

    /** @return contoh jadwal pemberian makan yang sesuai kebiasaan kelompok ini */
    public abstract String getJadwalMakan();

    @Override
    public String toString() {
        return nama;
    }
}
