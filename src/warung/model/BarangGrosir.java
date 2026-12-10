package warung.model;

import warung.util.Rupiah;

/**
 * Barang yang harganya lebih murah jika dibeli dalam jumlah banyak,
 * misalnya mi instan per dus (40 pcs).
 */
public class BarangGrosir extends Barang {

    private final int minimalGrosir;
    private final int hargaGrosir;

    public BarangGrosir(String kode, String nama, int hargaBeli, int hargaJual, int stok, int stokMinimum,
                        int minimalGrosir, int hargaGrosir) {
        super(kode, nama, hargaBeli, hargaJual, stok, stokMinimum);
        if (minimalGrosir < 2) {
            throw new IllegalArgumentException("Minimal grosir paling sedikit 2");
        }
        if (hargaGrosir < hargaBeli || hargaGrosir >= hargaJual) {
            throw new IllegalArgumentException("Harga grosir harus di antara harga beli dan harga eceran");
        }
        this.minimalGrosir = minimalGrosir;
        this.hargaGrosir = hargaGrosir;
    }

    @Override
    public int hitungHarga(int jumlah) {
        int hargaSatuan = (jumlah >= minimalGrosir) ? hargaGrosir : getHargaJual();
        return hargaSatuan * jumlah;
    }

    @Override
    public int hitungModal(int jumlah) {
        return getHargaBeli() * jumlah;
    }

    @Override
    public String getJenis() {
        return "Grosir";
    }

    @Override
    public String getSatuan() {
        return "pcs";
    }

    @Override
    public String getInfoHarga() {
        return super.getInfoHarga() + " (>=" + minimalGrosir + ": " + Rupiah.format(hargaGrosir) + ")";
    }

    public int getMinimalGrosir() {
        return minimalGrosir;
    }

    public int getHargaGrosir() {
        return hargaGrosir;
    }
}
