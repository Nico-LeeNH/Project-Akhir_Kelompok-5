package backend.model;

/** Satwa reptil: berdarah dingin dan bertubuh bersisik. */
public class Reptil extends Satwa {

    public Reptil(String nama, String namaLatin, String asal, String habitat,
              String makanan, String statusKonservasi) {
        super(nama, namaLatin, asal, habitat, makanan, statusKonservasi);
    }

    @Override
    public String getKelompok() {
        return "Reptil";
    }

    @Override
    public String getCiriKelompok() {
        return "Berdarah dingin, tubuh bersisik, dan sering berjemur.";
    }

    @Override
    public String getJadwalMakan() {
        return "Beberapa kali dalam seminggu.";
    }
}
