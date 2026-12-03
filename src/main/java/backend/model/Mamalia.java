package backend.model;

/** Satwa mamalia: berdarah panas, melahirkan, dan menyusui. */
public class Mamalia extends Satwa {

    public Mamalia(String nama, String namaLatin, String asal, String habitat,
              String makanan, String statusKonservasi) {
        super(nama, namaLatin, asal, habitat, makanan, statusKonservasi);
    }

    @Override
    public String getKelompok() {
        return "Mamalia";
    }

    @Override
    public String getCiriKelompok() {
        return "Berdarah panas, melahirkan, dan menyusui anaknya.";
    }

    @Override
    public String getJadwalMakan() {
        return "2 kali sehari (pagi dan sore).";
    }
}
