package warung.pembayaran;

import warung.exception.PembayaranDitolakException;
import warung.model.Transaksi;

/**
 * QRIS statis yang ditempel di etalase warung. Pembeli scan lalu kasir
 * mengecek notifikasi masuk (disimulasikan selalu berhasil untuk nominal wajar).
 */
public class BayarQris implements MetodeBayar {

    public static final int MINIMAL = 1_000;
    private String referensi = "-";

    @Override
    public void bayar(Transaksi transaksi, int total) throws PembayaranDitolakException {
        if (total < MINIMAL) {
            throw new PembayaranDitolakException("QRIS minimal Rp1.000");
        }
        referensi = "QR-" + transaksi.getNomor();
    }

    @Override
    public String getNama() {
        return "QRIS";
    }

    @Override
    public String getKeterangan() {
        return "Pembayaran QRIS diterima, ref " + referensi;
    }

    @Override
    public boolean isUangMasuk() {
        return true;
    }
}
