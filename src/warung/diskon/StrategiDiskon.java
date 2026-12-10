package warung.diskon;

import warung.model.Transaksi;

/**
 * Strategy Pattern: setiap jenis diskon punya cara hitung potongan sendiri.
 */
public interface StrategiDiskon {

    int hitungPotongan(Transaksi transaksi);

    String getNama();
}
