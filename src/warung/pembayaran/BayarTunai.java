package warung.pembayaran;

import warung.exception.PembayaranDitolakException;
import warung.model.Transaksi;
import warung.util.Rupiah;

public class BayarTunai implements MetodeBayar {

    private final int uangDiterima;
    private int kembalian;

    public BayarTunai(int uangDiterima) {
        if (uangDiterima <= 0) {
            throw new IllegalArgumentException("Uang yang diterima harus lebih dari 0");
        }
        this.uangDiterima = uangDiterima;
    }

    @Override
    public void bayar(Transaksi transaksi, int total) throws PembayaranDitolakException {
        if (uangDiterima < total) {
            throw new PembayaranDitolakException("Uang kurang " + Rupiah.format(total - uangDiterima));
        }
        kembalian = uangDiterima - total;
    }

    @Override
    public String getNama() {
        return "Tunai";
    }

    @Override
    public String getKeterangan() {
        return "Uang " + Rupiah.format(uangDiterima) + ", kembali " + Rupiah.format(kembalian);
    }

    @Override
    public boolean isUangMasuk() {
        return true;
    }

    public int getKembalian() {
        return kembalian;
    }
}
