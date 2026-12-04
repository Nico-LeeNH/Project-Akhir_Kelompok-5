package backend.repository;

/** Dilempar saat data gagal dibaca atau ditulis ke penyimpanan (misalnya penyimpanan tidak dapat diakses). */
public class PenyimpananException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public PenyimpananException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }
}
