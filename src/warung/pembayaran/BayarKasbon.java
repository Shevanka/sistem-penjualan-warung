package warung.pembayaran;

import warung.exception.PembayaranDitolakException;
import warung.model.Pelanggan;
import warung.model.PelangganLangganan;
import warung.model.Transaksi;
import warung.util.Rupiah;

/**
 * Bayar belakangan (ngutang). Hanya pelanggan langganan yang boleh,
 * dan total utangnya tidak boleh melewati limit.
 */
public class BayarKasbon implements MetodeBayar {

    private int sisaUtangSetelahnya;

    @Override
    public void bayar(Transaksi transaksi, int total) throws PembayaranDitolakException {
        Pelanggan pelanggan = transaksi.getPelanggan();
        if (!pelanggan.bolehKasbon(total)) {   // dynamic dispatch: Umum selalu false
            if (pelanggan instanceof PelangganLangganan) {
                PelangganLangganan p = (PelangganLangganan) pelanggan;
                throw new PembayaranDitolakException("Kasbon " + p.getNama() + " melebihi limit (sisa limit "
                        + Rupiah.format(p.getSisaLimit()) + ")");
            }
            throw new PembayaranDitolakException("Pembeli umum tidak bisa kasbon");
        }
        PelangganLangganan langganan = (PelangganLangganan) pelanggan;
        langganan.tambahUtang(total, transaksi.getNomor());
        sisaUtangSetelahnya = langganan.getSisaUtang();
    }

    @Override
    public String getNama() {
        return "Kasbon";
    }

    @Override
    public String getKeterangan() {
        return "Dicatat sebagai utang, total utang " + Rupiah.format(sisaUtangSetelahnya);
    }

    @Override
    public boolean isUangMasuk() {
        return false;
    }
}
