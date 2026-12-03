package backend.model;

/**
 * Tiket untuk rombongan (sekolah, kantor, keluarga besar).
 * Diskon 15% hanya berlaku jika jumlah tiket mencapai batas minimal rombongan.
 */
public class TiketRombongan extends Tiket {

    private static final int HARGA = 45_000;
    private static final int MINIMAL_ROMBONGAN = 10;
    private static final int PERSEN_DISKON = 15;

    public TiketRombongan() {
        super("Rombongan", "Min. " + MINIMAL_ROMBONGAN + " orang", HARGA);
    }

    @Override
    public int hitungHarga(int jumlah) {
        int total = hargaDasar(jumlah);
        if (jumlah >= MINIMAL_ROMBONGAN) {
            total -= total * PERSEN_DISKON / 100;
        }
        return total;
    }

    @Override
    public String getKeteranganDiskon(int jumlah) {
        if (jumlah >= MINIMAL_ROMBONGAN) {
            return "Diskon rombongan " + PERSEN_DISKON + "% berlaku.";
        }
        int kurang = MINIMAL_ROMBONGAN - jumlah;
        return "Tambah " + kurang + " tiket lagi untuk mendapat diskon " + PERSEN_DISKON + "%.";
    }
}
