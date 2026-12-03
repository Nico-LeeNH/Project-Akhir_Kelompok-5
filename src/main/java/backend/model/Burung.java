package backend.model;

/** Satwa burung: berbulu dan berkembang biak dengan bertelur. */
public class Burung extends Satwa {

    public Burung(String nama, String namaLatin, String asal, String habitat,
              String makanan, String statusKonservasi) {
        super(nama, namaLatin, asal, habitat, makanan, statusKonservasi);
    }

    @Override
    public String getKelompok() {
        return "Burung";
    }

    @Override
    public String getCiriKelompok() {
        return "Berbulu, bersayap, dan berkembang biak dengan bertelur.";
    }

    @Override
    public String getJadwalMakan() {
        return "1 kali sehari (pagi hari).";
    }
}
