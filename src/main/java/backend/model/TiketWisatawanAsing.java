package backend.model;

import backend.util.FormatUtil;

/**
 * Tiket untuk wisatawan mancanegara.
 * Tarif lebih tinggi dan ditambah biaya layanan tetap per transaksi (bukan per orang).
 */
public class TiketWisatawanAsing extends Tiket {

    private static final int HARGA = 120_000;
    private static final int BIAYA_LAYANAN = 10_000;

    public TiketWisatawanAsing() {
        super("Wisatawan Asing", "Wajib membawa paspor", HARGA);
    }

    @Override
    public int hitungHarga(int jumlah) {
        return hargaDasar(jumlah) + BIAYA_LAYANAN;
    }

    @Override
    public String getKeteranganDiskon(int jumlah) {
        return "Termasuk biaya layanan " + FormatUtil.rupiah(BIAYA_LAYANAN) + " per transaksi.";
    }
}
