package warung.model;

import warung.util.Rupiah;

/**
 * Barang yang ditimbang (beras, gula, telur). Harga disimpan per kg,
 * stok dan jumlah beli disimpan dalam gram.
 */
public class BarangTimbang extends Barang {

    public static final int MINIMAL_GRAM = 250;
    public static final int KELIPATAN_GRAM = 250;

    public BarangTimbang(String kode, String nama, int hargaBeliPerKg, int hargaJualPerKg, int stokGram,
                         int stokMinimumGram) {
        super(kode, nama, hargaBeliPerKg, hargaJualPerKg, stokGram, stokMinimumGram);
    }

    @Override
    public int hitungHarga(int gram) {
        return (int) Math.round(getHargaJual() * gram / 1000.0);
    }

    @Override
    public int hitungModal(int gram) {
        return (int) Math.round(getHargaBeli() * gram / 1000.0);
    }

    @Override
    public String getJenis() {
        return "Timbang";
    }

    @Override
    public String getSatuan() {
        return "gram";
    }

    /** Timbangan warung hanya melayani minimal 1/4 kg dengan kelipatan 1/4 kg. */
    @Override
    public void validasiJumlah(int gram) {
        if (gram < MINIMAL_GRAM || gram % KELIPATAN_GRAM != 0) {
            throw new IllegalArgumentException("Barang timbang minimal " + MINIMAL_GRAM
                    + " gram dan kelipatan " + KELIPATAN_GRAM + " gram");
        }
    }

    @Override
    public String getInfoStok() {
        return Rupiah.kg(getStok());
    }

    @Override
    public String getInfoHarga() {
        return Rupiah.format(getHargaJual()) + "/kg";
    }
}
