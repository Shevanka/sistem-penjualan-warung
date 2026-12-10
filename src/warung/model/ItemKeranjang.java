package warung.model;

import warung.util.Rupiah;

/**
 * Satu baris barang di keranjang transaksi.
 */
public class ItemKeranjang {

    private final Barang barang;
    private final int jumlah;

    public ItemKeranjang(Barang barang, int jumlah) {
        if (barang == null) {
            throw new IllegalArgumentException("Barang wajib diisi");
        }
        barang.validasiJumlah(jumlah); // aturan jumlah berbeda tiap jenis barang
        this.barang = barang;
        this.jumlah = jumlah;
    }

    public int getSubtotal() {
        return barang.hitungHarga(jumlah);  // dynamic dispatch
    }

    public int getModal() {
        return barang.hitungModal(jumlah);  // dynamic dispatch
    }

    public Barang getBarang() {
        return barang;
    }

    public int getJumlah() {
        return jumlah;
    }

    public String getJumlahTampil() {
        return (barang instanceof BarangTimbang) ? Rupiah.kg(jumlah) : jumlah + " pcs";
    }

    @Override
    public String toString() {
        return String.format("%-22s %10s %12s", barang.getNama(), getJumlahTampil(), Rupiah.format(getSubtotal()));
    }
}
