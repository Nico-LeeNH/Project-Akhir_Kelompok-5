package backend.controller;

/**
 * Exception untuk kesalahan input pemesanan (nama kosong, tanggal salah, dst).
 * Pesan exception ditulis agar langsung bisa ditampilkan kepada pengguna.
 */
public class PemesananException extends Exception {

    private static final long serialVersionUID = 1L;

    public PemesananException(String message) {
        super(message);
    }
}