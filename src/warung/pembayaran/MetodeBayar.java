package warung.pembayaran;

import warung.exception.PembayaranDitolakException;
import warung.model.Transaksi;

/**
 * Kontrak semua cara bayar di warung: tunai, QRIS, atau kasbon.
 */
public interface MetodeBayar {

    void bayar(Transaksi transaksi, int total) throws PembayaranDitolakException;

    String getNama();

    String getKeterangan();

    /** true jika uang langsung masuk ke kas (bukan utang). */
    boolean isUangMasuk();
}
