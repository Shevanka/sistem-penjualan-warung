package warung.diskon;

import warung.model.Transaksi;

/**
 * Potongan persen sesuai jenis pelanggan. Pelanggan umum mendapat 0%,
 * pelanggan langganan 5% (nilai persen diambil dari objek pelanggan).
 */
public class DiskonLangganan implements StrategiDiskon {

    @Override
    public int hitungPotongan(Transaksi transaksi) {
        int persen = transaksi.getPelanggan().getPersenPotongan(); // dynamic dispatch
        return (int) Math.round(transaksi.getSubtotal() * persen / 100.0);
    }

    @Override
    public String getNama() {
        return "Diskon langganan";
    }
}
