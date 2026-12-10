package warung.model;

/**
 * Barang yang dijual per biji dengan harga tetap, misalnya sabun atau gas LPG.
 */
public class BarangEceran extends Barang {

    public BarangEceran(String kode, String nama, int hargaBeli, int hargaJual, int stok, int stokMinimum) {
        super(kode, nama, hargaBeli, hargaJual, stok, stokMinimum);
    }

    @Override
    public int hitungHarga(int jumlah) {
        return getHargaJual() * jumlah;
    }

    @Override
    public int hitungModal(int jumlah) {
        return getHargaBeli() * jumlah;
    }

    @Override
    public String getJenis() {
        return "Eceran";
    }

    @Override
    public String getSatuan() {
        return "pcs";
    }
}
