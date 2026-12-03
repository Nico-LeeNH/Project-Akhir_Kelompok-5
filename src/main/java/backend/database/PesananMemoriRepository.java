package backend.database;

import backend.model.HargaTiket;
import backend.model.Pesanan;

import java.util.ArrayList;
import java.util.List;

/** Penyimpanan sementara di memori: data hilang saat aplikasi ditutup. Dipakai jika database tidak tersedia. */
public class PesananMemoriRepository implements PesananRepository {

    private final List<Pesanan> data = new ArrayList<>();

    @Override
    public void simpan(Pesanan pesanan) {
        data.add(pesanan);
    }

    @Override
    public boolean hapus(String kode) {
        return data.removeIf(p -> p.getKode().equals(kode));
    }

    @Override
    public List<Pesanan> semua(List<HargaTiket> daftarKategori) {
        return new ArrayList<>(data);
    }

    @Override
    public int nomorTerakhir() {
        return 0;
    }

    @Override
    public String getNama() {
        return "Memori";
    }
}
