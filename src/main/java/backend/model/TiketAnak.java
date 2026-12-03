package backend.model;

/** Tiket untuk anak-anak. Harganya sudah merupakan tarif khusus anak. */
public class TiketAnak extends Tiket {

    private static final int HARGA = 25_000;

    public TiketAnak() {
        super("Anak", "Usia 3 - 12 tahun", HARGA);
    }

    @Override
    public int hitungHarga(int jumlah) {
        return hargaDasar(jumlah);
    }

    @Override
    public String getKeteranganDiskon(int jumlah) {
        return "Tarif khusus anak (setengah harga dewasa).";
    }
}
