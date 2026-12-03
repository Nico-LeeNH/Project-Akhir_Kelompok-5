package backend.controller;

import backend.model.Burung;
import backend.model.Mamalia;
import backend.model.Reptil;
import backend.model.Satwa;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Pengendali katalog satwa: menyimpan daftar satwa dan melakukan pencarian.
 * Seluruh satwa disimpan sebagai tipe abstract class {@link Satwa} (POLYMORPHISM).
 */
public class KatalogController {

    public static final String SEMUA = "Semua";

    private final List<Satwa> daftar = new ArrayList<>();

    public KatalogController() {
        daftar.add(new Mamalia("Gajah Sumatera", "Elephas maximus sumatranus", "Pulau Sumatra",
                "Hutan hujan tropis dataran rendah",
                "Rumput, dedaunan, kulit kayu, dan buah", "Kritis (CR)"));
        daftar.add(new Mamalia("Harimau Sumatera", "Panthera tigris sumatrae", "Pulau Sumatra",
                "Hutan hujan tropis hingga hutan pegunungan",
                "Karnivora: rusa, babi hutan, dan kijang", "Kritis (CR)"));
        daftar.add(new Mamalia("Orangutan Sumatera", "Pongo abelii", "Sumatra bagian utara",
                "Hutan hujan tropis, hidup di atas pohon",
                "Buah, daun muda, dan serangga", "Kritis (CR)"));
        daftar.add(new Mamalia("Beruang Madu", "Helarctos malayanus", "Sumatra, Kalimantan, dan Asia Tenggara",
                "Hutan hujan tropis",
                "Madu, serangga, buah, dan umbi", "Rentan (VU)"));
        daftar.add(new Burung("Elang Jawa", "Nisaetus bartelsi", "Pulau Jawa",
                "Hutan primer dataran rendah hingga pegunungan",
                "Kadal, tikus, ular kecil, dan burung kecil", "Terancam (EN)"));
        daftar.add(new Burung("Merak Hijau", "Pavo muticus", "Pulau Jawa dan sebagian Asia Tenggara",
                "Hutan terbuka dan tepi sungai",
                "Biji-bijian, serangga, dan tunas", "Terancam (EN)"));
        daftar.add(new Burung("Kakatua Jambul Kuning", "Cacatua sulphurea", "Sulawesi dan Nusa Tenggara",
                "Hutan dan lahan terbuka",
                "Biji, buah, dan kacang-kacangan", "Kritis (CR)"));
        daftar.add(new Reptil("Komodo", "Varanus komodoensis", "Pulau Komodo, Rinca, dan Flores (NTT)",
                "Savana kering dan hutan musiman",
                "Rusa, babi hutan, dan bangkai", "Terancam (EN)"));
        daftar.add(new Reptil("Ular Sanca Kembang", "Malayopython reticulatus", "Asia Tenggara",
                "Hutan hujan, rawa, dan sekitar sungai",
                "Tikus, babi kecil, dan unggas", "Risiko Rendah (LC)"));
        daftar.add(new Reptil("Buaya Muara", "Crocodylus porosus", "Asia Tenggara hingga Australia utara",
                "Muara, rawa bakau, dan sungai",
                "Ikan, burung, dan mamalia", "Risiko Rendah (LC)"));
    }

    /** @return seluruh satwa (tidak bisa diubah dari luar) */
    public List<Satwa> getDaftar() {
        return Collections.unmodifiableList(daftar);
    }

    /** @return pilihan filter: "Semua" diikuti nama tiap kelompok satwa yang ada */
    public List<String> getDaftarKelompok() {
        Set<String> kelompok = new LinkedHashSet<>();
        kelompok.add(SEMUA);
        for (Satwa s : daftar) {
            kelompok.add(s.getKelompok());
        }
        return new ArrayList<>(kelompok);
    }

    /**
     * Mencari satwa berdasarkan kata kunci (nama, nama latin, atau habitat) dan kelompok.
     *
     * @param kataKunci teks pencarian, boleh kosong
     * @param kelompok  nama kelompok, atau {@link #SEMUA} / null untuk semua kelompok
     */
    public List<Satwa> cari(String kataKunci, String kelompok) {
        String kata = kataKunci == null ? "" : kataKunci.trim().toLowerCase(Locale.ROOT);
        boolean semuaKelompok = kelompok == null || SEMUA.equals(kelompok);
        List<Satwa> hasil = new ArrayList<>();
        for (Satwa s : daftar) {
            boolean cocokKelompok = semuaKelompok || s.getKelompok().equals(kelompok);
            boolean cocokKata = kata.isEmpty()
                    || s.getNama().toLowerCase(Locale.ROOT).contains(kata)
                    || s.getNamaLatin().toLowerCase(Locale.ROOT).contains(kata)
                    || s.getHabitat().toLowerCase(Locale.ROOT).contains(kata);
            if (cocokKelompok && cocokKata) {
                hasil.add(s);
            }
        }
        return hasil;
    }
}
