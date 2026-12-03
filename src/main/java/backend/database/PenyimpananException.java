package backend.database;

/** Dilempar saat data gagal dibaca atau ditulis ke penyimpanan (misalnya database tidak merespons). */
public class PenyimpananException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public PenyimpananException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }
}
