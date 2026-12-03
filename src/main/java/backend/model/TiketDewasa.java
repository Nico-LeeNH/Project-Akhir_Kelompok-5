package backend.model;

/** Tiket untuk pengunjung dewasa. Tarif normal tanpa diskon. */
public class TiketDewasa extends Tiket {

    private static final int HARGA = 50_000;

    public TiketDewasa() {
        super("Dewasa", "Usia 13 tahun ke atas", HARGA);
    }

    @Override
    public int hitungHarga(int jumlah) {
        return hargaDasar(jumlah);
    }

    @Override
    public String getKeteranganDiskon(int jumlah) {
        return "Tarif normal, tidak ada diskon.";
    }
}
