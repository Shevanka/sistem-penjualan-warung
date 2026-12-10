package warung.exception;

/**
 * Dilempar jika pembayaran tidak bisa diterima, misalnya uang kurang
 * atau kasbon melebihi limit.
 */
public class PembayaranDitolakException extends Exception {

    private static final long serialVersionUID = 1L;

    public PembayaranDitolakException(String pesan) {
        super(pesan);
    }
}
