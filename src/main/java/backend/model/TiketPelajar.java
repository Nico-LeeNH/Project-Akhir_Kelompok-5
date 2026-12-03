package backend.model;

/** Tiket untuk pelajar / mahasiswa. Mendapat diskon tetap 30%. */
public class TiketPelajar extends Tiket {

    private static final int HARGA = 50_000;
    private static final int PERSEN_DISKON = 30;

    public TiketPelajar() {
        super("Pelajar", "Dengan kartu pelajar / KTM", HARGA);
    }

    @Override
    public int hitungHarga(int jumlah) {
        int total = hargaDasar(jumlah);
        return total - (total * PERSEN_DISKON / 100);
    }

    @Override
    public String getKeteranganDiskon(int jumlah) {
        return "Diskon " + PERSEN_DISKON + "% (tunjukkan kartu pelajar / KTM saat masuk).";
    }
}
