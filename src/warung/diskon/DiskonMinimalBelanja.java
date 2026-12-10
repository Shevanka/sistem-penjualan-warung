package warung.diskon;

import warung.model.Transaksi;
import warung.util.Rupiah;

/**
 * Promo potongan tetap jika belanja mencapai nominal tertentu.
 */
public class DiskonMinimalBelanja implements StrategiDiskon {

    private final int minimalBelanja;
    private final int potongan;

    public DiskonMinimalBelanja(int minimalBelanja, int potongan) {
        if (minimalBelanja <= 0 || potongan <= 0 || potongan >= minimalBelanja) {
            throw new IllegalArgumentException("Aturan promo tidak valid");
        }
        this.minimalBelanja = minimalBelanja;
        this.potongan = potongan;
    }

    @Override
    public int hitungPotongan(Transaksi transaksi) {
        return (transaksi.getSubtotal() >= minimalBelanja) ? potongan : 0;
    }

    @Override
    public String getNama() {
        return "Promo min. " + Rupiah.format(minimalBelanja) + " potong " + Rupiah.format(potongan);
    }
}
